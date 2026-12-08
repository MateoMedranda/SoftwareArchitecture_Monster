package ec.edu.monster.servicios;

import ec.edu.monster.configuracion.TokenGenerador;
import ec.edu.monster.conexion.ConexionBDD;
import ec.edu.monster.controladores.TokenFiltro;
import ec.edu.monster.modelos.DAO.CuentaDAO;
import ec.edu.monster.modelos.DAO.EstablecimientoDAO;
import ec.edu.monster.modelos.DAO.PagoDAO;
import ec.edu.monster.modelos.DAO.PerteneceDAO;
import ec.edu.monster.modelos.DAO.RolDAO;
import ec.edu.monster.modelos.DAO.TransaccionDAO;
import ec.edu.monster.modelos.DTO.CodigoQRDTO;
import ec.edu.monster.modelos.DTO.CuentaDTO;
import ec.edu.monster.modelos.DTO.EstablecimientoDTO;
import ec.edu.monster.modelos.DTO.PagoDTO;
import ec.edu.monster.modelos.DTO.PerteneceDTO;
import ec.edu.monster.modelos.DTO.RolDTO;
import ec.edu.monster.modelos.DTO.TransaccionDTO;
import ec.edu.monster.modelos.Respuestas.LoginExcepcion;
import ec.edu.monster.modelos.Respuestas.RespuestaError;
import ec.edu.monster.modelos.Respuestas.TransaccionExcepcion;
import ec.edu.monster.recursos.SolicitudPagoQR;
import io.jsonwebtoken.Claims;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Procesamiento atomico de pagos QR. El debito al cliente, el credito al
 * comercio, el pago y sus dos movimientos se confirman en una sola
 * transaccion JDBC.
 */
@Stateless
public class PagoQRService {

    @EJB private PagoDAO pagoDAO;
    @EJB private CuentaDAO cuentaDAO;
    @EJB private PerteneceDAO perteneceDAO;
    @EJB private EstablecimientoDAO establecimientoDAO;
    @EJB private TransaccionDAO transaccionDAO;
    @EJB private RolDAO rolDAO;
    @EJB private QRService qrService;
    @EJB private TokenGenerador tokenGenerador;
    @EJB private ConexionBDD conexionBDD;
    @EJB private DisponibilidadCuentaServicio disponibilidadCuentaServicio;

    private Claims validarToken(String token) throws TransaccionExcepcion {
        try {
            return TokenFiltro.verificar(token, tokenGenerador);
        } catch (LoginExcepcion e) {
            throw new TransaccionExcepcion(e.getMessage(), e.getFaultInfo());
        }
    }

    private String rolNombre(String rolId) {
        try {
            RolDTO r = rolDAO.obtenerPorId(rolId);
            return r == null ? "" : r.getRolNombre();
        } catch (SQLException e) {
            return "";
        }
    }

    private boolean esAdmin(Claims claims) {
        return "ADMIN".equals(rolNombre(claims.get("rol", String.class)));
    }

    private boolean cuentaAsignada(String cuentaId, String usuarioId) {
        try {
            for (PerteneceDTO p : perteneceDAO.listarPorUsuario(usuarioId)) {
                if (cuentaId.equals(p.getCuentaId())) {
                    return true;
                }
            }
        } catch (SQLException ignored) {
            // Si no se puede comprobar la titularidad, se deniega la operacion.
        }
        return false;
    }

    public PagoDTO procesarPago(String tokenJwt, SolicitudPagoQR solicitud)
            throws TransaccionExcepcion {
        Claims claims = validarToken(tokenJwt);
        String usuarioId = claims.getSubject();
        final String claveIdempotencia = validarSolicitud(solicitud);

        try {
            PagoDTO existente = pagoDAO.obtenerPorClaveIdempotencia(claveIdempotencia);
            if (existente != null) {
                if (!usuarioId.equals(existente.getUsuarioId())) {
                    throw error("PAGO_DUPLICADO",
                            "La clave de idempotencia ya fue utilizada por otro usuario.",
                            "claveIdempotencia");
                }
                return existente;
            }
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudo verificar la idempotencia del pago.", e.getMessage(), e);
        }

        // Revalida el QR y el establecimiento fuera de la transaccion monetaria.
        CodigoQRDTO qr = qrService.validarQR(tokenJwt, solicitud.getToken());

        try {
            EstablecimientoDTO comercio = establecimientoDAO.obtenerPorId(qr.getEstablecimientoId());
            if (comercio == null) {
                throw error("ESTABLECIMIENTO_NO_ENCONTRADO",
                        "El establecimiento del QR ya no existe.", "token");
            }

            String origenId = cuentaDAO.resolverId(solicitud.getCuentaOrigenId());
            if (origenId == null) {
                throw error("CUENTA_NO_ENCONTRADA",
                        "La cuenta de origen indicada no existe.", "cuentaOrigenId");
            }
            if (origenId.equals(comercio.getCuentaReceptoraId())) {
                throw error("CUENTAS_IGUALES",
                        "La cuenta de origen no puede ser la cuenta receptora del comercio.",
                        "cuentaOrigenId");
            }
            if (!esAdmin(claims) && !cuentaAsignada(origenId, usuarioId)) {
                throw error("ACCESO_DENEGADO",
                        "La cuenta de origen no pertenece al cliente autenticado.", "cuentaOrigenId");
            }

            final String destinoId = comercio.getCuentaReceptoraId();
            final BigDecimal importe = solicitud.getImporte();
            final String referencia = "EB-QR-" + UUID.randomUUID().toString()
                    .replace("-", "").substring(0, 16).toUpperCase();

            return disponibilidadCuentaServicio.ejecutarExclusivo(
                    List.of(origenId, destinoId),
                    () -> ejecutarPago(origenId, destinoId, qr, comercio, usuarioId,
                            importe, claveIdempotencia, referencia));
        } catch (TransaccionExcepcion e) {
            throw e;
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudo preparar el pago QR.", e.getMessage(), e);
        }
    }

    private PagoDTO ejecutarPago(String origenId, String destinoId, CodigoQRDTO qr,
            EstablecimientoDTO comercio, String usuarioId, BigDecimal importe,
            String claveIdempotencia, String referencia) throws TransaccionExcepcion {
        try (Connection con = conexionBDD.getConexion()) {
            con.setAutoCommit(false);
            try {
                String primero = origenId.compareTo(destinoId) <= 0 ? origenId : destinoId;
                String segundo = origenId.compareTo(destinoId) <= 0 ? destinoId : origenId;

                CuentaDTO cuentaPrimera = cuentaDAO.obtenerPorIdParaActualizar(con, primero);
                CuentaDTO cuentaSegunda = cuentaDAO.obtenerPorIdParaActualizar(con, segundo);
                CuentaDTO origen = origenId.equals(primero) ? cuentaPrimera : cuentaSegunda;
                CuentaDTO destino = destinoId.equals(primero) ? cuentaPrimera : cuentaSegunda;

                if (origen == null || destino == null) {
                    throw error("CUENTA_NO_ENCONTRADA",
                            "No se encontraron las cuentas del pago.", "cuentaOrigenId");
                }
                if (!"ACTIVA".equalsIgnoreCase(origen.getCuentaEstado())
                        || !"ACTIVA".equalsIgnoreCase(destino.getCuentaEstado())) {
                    throw error("CUENTA_INACTIVA",
                            "La cuenta de origen o la cuenta receptora esta inactiva.", "cuentaOrigenId");
                }
                if (origen.getCuentaSaldo().compareTo(importe) < 0) {
                    throw error("SALDO_INSUFICIENTE",
                            "La cuenta de origen no tiene saldo suficiente para el pago.", "importe");
                }

                BigDecimal saldoOrigenPosterior = origen.getCuentaSaldo().subtract(importe);
                BigDecimal saldoDestinoPosterior = destino.getCuentaSaldo().add(importe);
                LocalDateTime ahora = LocalDateTime.now();

                cuentaDAO.actualizarSaldo(con, origenId, saldoOrigenPosterior);
                cuentaDAO.actualizarSaldo(con, destinoId, saldoDestinoPosterior);

                PagoDTO pago = new PagoDTO();
                pago.setPagoId(UUID.randomUUID().toString());
                pago.setPagoReferencia(referencia);
                pago.setUsuarioId(usuarioId);
                pago.setCuentaOrigenId(origenId);
                pago.setCuentaOrigenNumero(origen.getCuentaNumero());
                pago.setEstablecimientoId(comercio.getEstablecimientoId());
                pago.setEstablecimientoNombre(comercio.getEstablecimientoNombre());
                pago.setQrId(qr.getQrId());
                pago.setPagoImporte(importe);
                pago.setPagoMoneda("USD");
                pago.setPagoEstado("CONFIRMADO");
                pago.setPagoClaveIdempotencia(claveIdempotencia);
                pago.setPagoFechaPago(ahora);
                pago.setPagoCreadoEn(ahora);
                pago.setSaldoOrigenPosterior(saldoOrigenPosterior);
                pagoDAO.insertar(con, pago);

                TransaccionDTO debito = movimiento(origenId, importe,
                        "PAGO_QR_SALIDA#" + referencia,
                        origen.getCuentaSaldo(), saldoOrigenPosterior, usuarioId, ahora);
                TransaccionDTO credito = movimiento(destinoId, importe,
                        "PAGO_QR_ENTRADA#" + referencia,
                        destino.getCuentaSaldo(), saldoDestinoPosterior, usuarioId, ahora);
                transaccionDAO.insertar(con, debito);
                transaccionDAO.insertar(con, credito);

                con.commit();
                return pago;
            } catch (SQLException e) {
                con.rollback();
                if (esClaveIdempotenteDuplicada(e)) {
                    PagoDTO existente = pagoDAO.obtenerPorClaveIdempotencia(claveIdempotencia);
                    if (existente != null) {
                        return existente;
                    }
                }
                throw e;
            } catch (TransaccionExcepcion e) {
                con.rollback();
                throw e;
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudo procesar el pago QR.", e.getMessage(), e);
        }
    }

    public List<PagoDTO> listarPagos(String tokenJwt, String establecimientoId)
            throws TransaccionExcepcion {
        Claims claims = validarToken(tokenJwt);
        try {
            if (esAdmin(claims)) {
                if (establecimientoId != null && !establecimientoId.isBlank()) {
                    return pagoDAO.listarPorEstablecimiento(establecimientoId.trim());
                }
                return pagoDAO.listarTodos();
            }
            return pagoDAO.listarPorUsuario(claims.getSubject());
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudo consultar el historial de pagos.", e.getMessage(), e);
        }
    }

    public PagoDTO obtenerPago(String tokenJwt, String pagoId) throws TransaccionExcepcion {
        Claims claims = validarToken(tokenJwt);
        try {
            PagoDTO pago = pagoDAO.obtenerPorId(pagoId);
            if (pago == null) {
                throw error("PAGO_NO_ENCONTRADO", "El pago indicado no existe.", "pagoId");
            }
            if (!esAdmin(claims) && !claims.getSubject().equals(pago.getUsuarioId())) {
                throw error("ACCESO_DENEGADO", "Solo el titular o un administrador puede ver este pago.", "pagoId");
            }
            return pago;
        } catch (TransaccionExcepcion e) {
            throw e;
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudo consultar el pago.", e.getMessage(), e);
        }
    }

    public PagoDTO anularPago(String tokenJwt, String pagoId) throws TransaccionExcepcion {
        Claims claims = validarToken(tokenJwt);
        if (!esAdmin(claims)) {
            throw error("ACCESO_DENEGADO", "Solo un administrador puede anular un pago QR.", "token");
        }

        PagoDTO pago;
        try {
            pago = pagoDAO.obtenerPorId(pagoId);
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudo consultar el pago.", e.getMessage(), e);
        }
        if (pago == null) {
            throw error("PAGO_NO_ENCONTRADO", "El pago indicado no existe.", "pagoId");
        }
        if ("ANULADO".equalsIgnoreCase(pago.getPagoEstado())) {
            return pago;
        }
        if (!"CONFIRMADO".equalsIgnoreCase(pago.getPagoEstado())) {
            throw error("PAGO_NO_ANULABLE", "Solo se pueden anular pagos confirmados.", "pagoId");
        }

        EstablecimientoDTO comercio;
        try {
            comercio = establecimientoDAO.obtenerPorId(pago.getEstablecimientoId());
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudo consultar el establecimiento.", e.getMessage(), e);
        }
        if (comercio == null) {
            throw error("ESTABLECIMIENTO_NO_ENCONTRADO", "El establecimiento del pago no existe.", "pagoId");
        }

        final String origenId = pago.getCuentaOrigenId();
        final String destinoId = comercio.getCuentaReceptoraId();
        final BigDecimal importe = pago.getPagoImporte();

        return disponibilidadCuentaServicio.ejecutarExclusivo(
                List.of(origenId, destinoId),
                () -> ejecutarAnulacion(pagoId, origenId, destinoId, importe, claims.getSubject()));
    }

    private PagoDTO ejecutarAnulacion(String pagoId, String origenId, String destinoId,
            BigDecimal importe, String usuarioAdmin) throws TransaccionExcepcion {
        try (Connection con = conexionBDD.getConexion()) {
            con.setAutoCommit(false);
            try {
                PagoDTO pago = pagoDAO.obtenerPorIdParaActualizar(con, pagoId);
                if (pago == null) {
                    throw error("PAGO_NO_ENCONTRADO", "El pago indicado no existe.", "pagoId");
                }
                if ("ANULADO".equalsIgnoreCase(pago.getPagoEstado())) {
                    con.rollback();
                    return pago;
                }
                if (!"CONFIRMADO".equalsIgnoreCase(pago.getPagoEstado())) {
                    throw error("PAGO_NO_ANULABLE", "Solo se pueden anular pagos confirmados.", "pagoId");
                }

                String primero = origenId.compareTo(destinoId) <= 0 ? origenId : destinoId;
                String segundo = origenId.compareTo(destinoId) <= 0 ? destinoId : origenId;
                CuentaDTO cuentaPrimera = cuentaDAO.obtenerPorIdParaActualizar(con, primero);
                CuentaDTO cuentaSegunda = cuentaDAO.obtenerPorIdParaActualizar(con, segundo);
                CuentaDTO origen = origenId.equals(primero) ? cuentaPrimera : cuentaSegunda;
                CuentaDTO destino = destinoId.equals(primero) ? cuentaPrimera : cuentaSegunda;

                if (origen == null || destino == null) {
                    throw error("CUENTA_NO_ENCONTRADA", "No se encontraron las cuentas del pago.", "pagoId");
                }
                if (destino.getCuentaSaldo().compareTo(importe) < 0) {
                    throw error("SALDO_INSUFICIENTE",
                            "La cuenta del comercio no tiene saldo suficiente para la anulacion.", "pagoId");
                }

                BigDecimal saldoOrigenPosterior = origen.getCuentaSaldo().add(importe);
                BigDecimal saldoDestinoPosterior = destino.getCuentaSaldo().subtract(importe);
                LocalDateTime ahora = LocalDateTime.now();

                cuentaDAO.actualizarSaldo(con, origenId, saldoOrigenPosterior);
                cuentaDAO.actualizarSaldo(con, destinoId, saldoDestinoPosterior);

                transaccionDAO.insertar(con, movimiento(destinoId, importe,
                        "PAGO_QR_ANULACION_SALIDA#" + pago.getPagoReferencia(),
                        destino.getCuentaSaldo(), saldoDestinoPosterior, usuarioAdmin, ahora));
                transaccionDAO.insertar(con, movimiento(origenId, importe,
                        "PAGO_QR_ANULACION_ENTRADA#" + pago.getPagoReferencia(),
                        origen.getCuentaSaldo(), saldoOrigenPosterior, usuarioAdmin, ahora));

                pagoDAO.actualizarEstado(con, pagoId, "ANULADO");
                con.commit();
                pago.setPagoEstado("ANULADO");
                pago.setSaldoOrigenPosterior(saldoOrigenPosterior);
                return pago;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } catch (TransaccionExcepcion e) {
                con.rollback();
                throw e;
            } finally {
                try {
                    con.setAutoCommit(true);
                } catch (SQLException ignored) {
                }
            }
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudo anular el pago QR.", e.getMessage(), e);
        }
    }

    private TransaccionDTO movimiento(String cuentaId, BigDecimal importe, String tipo,
            BigDecimal saldoAnterior, BigDecimal saldoPosterior, String creadoPor,
            LocalDateTime fecha) {
        TransaccionDTO t = new TransaccionDTO();
        t.setTransaccionId(UUID.randomUUID().toString());
        t.setCuentaId(cuentaId);
        t.setTransaccionSaldo(importe);
        t.setTransaccionTipo(tipo);
        t.setTransaccionSaldoAnterior(saldoAnterior);
        t.setTransaccionSaldoPosterior(saldoPosterior);
        t.setTransaccionCreadoEn(fecha);
        t.setTransaccionCreadoPor(creadoPor);
        return t;
    }

    private String validarSolicitud(SolicitudPagoQR s) throws TransaccionExcepcion {
        if (s == null) {
            throw error("CAMPO_REQUERIDO", "El cuerpo de la solicitud es obligatorio.", "solicitud");
        }
        if (s.getToken() == null || s.getToken().trim().isEmpty()) {
            throw error("CAMPO_REQUERIDO", "El token del QR es obligatorio.", "token");
        }
        if (s.getCuentaOrigenId() == null || s.getCuentaOrigenId().trim().isEmpty()) {
            throw error("CAMPO_REQUERIDO", "La cuenta de origen es obligatoria.", "cuentaOrigenId");
        }
        if (s.getImporte() == null || s.getImporte().compareTo(BigDecimal.ZERO) <= 0) {
            throw error("IMPORTE_INVALIDO", "El importe debe ser mayor que cero.", "importe");
        }
        if (s.getImporte().scale() > 2) {
            throw error("IMPORTE_INVALIDO", "El importe admite como maximo dos decimales.", "importe");
        }
        if (s.getClaveIdempotencia() == null || s.getClaveIdempotencia().trim().isEmpty()) {
            throw error("CAMPO_REQUERIDO", "La clave de idempotencia es obligatoria.", "claveIdempotencia");
        }
        String clave = s.getClaveIdempotencia().trim();
        if (clave.length() > 64) {
            throw error("CLAVE_IDEMPOTENCIA_INVALIDA",
                    "La clave de idempotencia no puede superar 64 caracteres.", "claveIdempotencia");
        }
        return clave;
    }

    private boolean esClaveIdempotenteDuplicada(SQLException e) {
        return "23000".equals(e.getSQLState()) && e.getMessage() != null
                && (e.getMessage().contains("UK_PAGO_IDEMPOTENCIA")
                    || e.getMessage().contains("UK_PAGO_REFERENCIA"));
    }

    private TransaccionExcepcion error(String codigo, String mensaje, String campo) {
        return new TransaccionExcepcion(mensaje, new RespuestaError(codigo, mensaje, campo));
    }

    private TransaccionExcepcion error(String codigo, String mensaje, String detalle, Throwable causa) {
        return new TransaccionExcepcion(mensaje, new RespuestaError(codigo, mensaje, detalle), causa);
    }
}
