package ec.edu.monster.servicios;

import ec.edu.monster.configuracion.TokenGenerador;
import ec.edu.monster.controladores.TokenFiltro;
import ec.edu.monster.integracion.QRGenerator;
import ec.edu.monster.modelos.DAO.CodigoQRDAO;
import ec.edu.monster.modelos.DAO.CuentaDAO;
import ec.edu.monster.modelos.DAO.EstablecimientoDAO;
import ec.edu.monster.modelos.DAO.RolDAO;
import ec.edu.monster.modelos.DTO.CodigoQRDTO;
import ec.edu.monster.modelos.DTO.CuentaDTO;
import ec.edu.monster.modelos.DTO.EstablecimientoDTO;
import ec.edu.monster.modelos.DTO.RolDTO;
import ec.edu.monster.modelos.Respuestas.LoginExcepcion;
import ec.edu.monster.modelos.Respuestas.RespuestaError;
import ec.edu.monster.modelos.Respuestas.TransaccionExcepcion;
import ec.edu.monster.recursos.SolicitudRegistroEstablecimiento;
import io.jsonwebtoken.Claims;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Reglas de negocio para establecimientos y codigos QR.
 */
@Stateless
public class QRService {

    public static final String PREFIJO_QR = "EUREKABANK|PAY|";

    @EJB private EstablecimientoDAO establecimientoDAO;
    @EJB private CodigoQRDAO codigoQRDAO;
    @EJB private CuentaDAO cuentaDAO;
    @EJB private RolDAO rolDAO;
    @EJB private TokenGenerador tokenGenerador;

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

    private void exigirAdmin(Claims claims) throws TransaccionExcepcion {
        if (!"ADMIN".equals(rolNombre(claims.get("rol", String.class)))) {
            throw error("ACCESO_DENEGADO",
                    "Solo el administrador puede gestionar establecimientos y codigos QR.",
                    "token");
        }
    }

    public EstablecimientoDTO registrarEstablecimiento(String token,
            SolicitudRegistroEstablecimiento solicitud) throws TransaccionExcepcion {
        Claims claims = validarToken(token);
        exigirAdmin(claims);

        if (solicitud == null) {
            throw error("CAMPO_REQUERIDO", "El cuerpo de la solicitud es obligatorio.", "solicitud");
        }
        String nombre = texto(solicitud.getNombre());
        String ruc = texto(solicitud.getRuc());
        String referenciaCuenta = texto(solicitud.getCuentaReceptoraId());

        if (nombre == null || nombre.length() > 120) {
            throw error("CAMPO_REQUERIDO", "El nombre del establecimiento es obligatorio (maximo 120 caracteres).", "nombre");
        }
        if (ruc == null || !ruc.matches("\\d{10,20}")) {
            throw error("RUC_INVALIDO", "El RUC debe contener entre 10 y 20 digitos.", "ruc");
        }
        if (referenciaCuenta == null) {
            throw error("CAMPO_REQUERIDO", "La cuenta receptora es obligatoria.", "cuentaReceptoraId");
        }

        try {
            String cuentaId = cuentaDAO.resolverId(referenciaCuenta);
            if (cuentaId == null) {
                throw error("CUENTA_NO_ENCONTRADA", "La cuenta receptora indicada no existe.", "cuentaReceptoraId");
            }
            CuentaDTO cuenta = cuentaDAO.obtenerPorId(cuentaId);
            if (cuenta == null || !"ACTIVA".equalsIgnoreCase(cuenta.getCuentaEstado())) {
                throw error("CUENTA_INACTIVA", "La cuenta receptora debe existir y estar activa.", "cuentaReceptoraId");
            }
            if (establecimientoDAO.obtenerPorRuc(ruc) != null) {
                throw error("RUC_DUPLICADO", "Ya existe un establecimiento con ese RUC.", "ruc");
            }
            if (establecimientoDAO.obtenerPorCuenta(cuentaId) != null) {
                throw error("CUENTA_YA_ASOCIADA", "La cuenta receptora ya pertenece a otro establecimiento.", "cuentaReceptoraId");
            }

            EstablecimientoDTO e = new EstablecimientoDTO();
            e.setEstablecimientoId(UUID.randomUUID().toString());
            e.setEstablecimientoNombre(nombre);
            e.setEstablecimientoRuc(ruc);
            e.setEstablecimientoDireccion(texto(solicitud.getDireccion()));
            e.setEstablecimientoTelefono(texto(solicitud.getTelefono()));
            e.setEstablecimientoCorreo(texto(solicitud.getCorreo()));
            e.setCuentaReceptoraId(cuentaId);
            e.setEstablecimientoEstado("ACTIVO");
            establecimientoDAO.insertar(e);
            return establecimientoDAO.obtenerPorId(e.getEstablecimientoId());
        } catch (TransaccionExcepcion ex) {
            throw ex;
        } catch (SQLException ex) {
            throw error("ERROR_BASE_DATOS", "No se pudo registrar el establecimiento.", ex.getMessage(), ex);
        }
    }

    public List<EstablecimientoDTO> listarEstablecimientos(String token) throws TransaccionExcepcion {
        Claims claims = validarToken(token);
        exigirAdmin(claims);
        try {
            return establecimientoDAO.listarTodos();
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudieron listar los establecimientos.", e.getMessage(), e);
        }
    }

    public CodigoQRDTO generarCodigo(String token, String establecimientoId, Integer diasVigencia)
            throws TransaccionExcepcion {
        Claims claims = validarToken(token);
        exigirAdmin(claims);

        String id = texto(establecimientoId);
        if (id == null) {
            throw error("CAMPO_REQUERIDO", "El establecimiento es obligatorio.", "establecimientoId");
        }
        if (diasVigencia != null && (diasVigencia < 1 || diasVigencia > 3650)) {
            throw error("VIGENCIA_INVALIDA", "La vigencia debe estar entre 1 y 3650 dias.", "diasVigencia");
        }

        try {
            EstablecimientoDTO e = establecimientoDAO.obtenerPorId(id);
            if (e == null) {
                throw error("ESTABLECIMIENTO_NO_ENCONTRADO", "El establecimiento indicado no existe.", "establecimientoId");
            }
            if (!"ACTIVO".equalsIgnoreCase(e.getEstablecimientoEstado())) {
                throw error("ESTABLECIMIENTO_INACTIVO", "El establecimiento debe estar activo para generar un QR.", "establecimientoId");
            }

            CodigoQRDTO q = new CodigoQRDTO();
            q.setQrId(UUID.randomUUID().toString());
            q.setEstablecimientoId(id);
            q.setQrToken(UUID.randomUUID().toString());
            q.setQrEstado("ACTIVO");
            q.setQrExpiraEn(diasVigencia == null ? null : LocalDateTime.now().plusDays(diasVigencia));
            codigoQRDAO.insertar(q);
            return validarCodigo(q.getQrId());
        } catch (TransaccionExcepcion ex) {
            throw ex;
        } catch (SQLException ex) {
            throw error("ERROR_BASE_DATOS", "No se pudo generar el codigo QR.", ex.getMessage(), ex);
        }
    }

    public List<CodigoQRDTO> listarCodigos(String token, String establecimientoId)
            throws TransaccionExcepcion {
        Claims claims = validarToken(token);
        exigirAdmin(claims);
        try {
            return codigoQRDAO.listarPorEstablecimiento(establecimientoId);
        } catch (SQLException e) {
            throw error("ERROR_BASE_DATOS", "No se pudieron listar los codigos QR.", e.getMessage(), e);
        }
    }

    /**
     * Valida un QR leido por el cliente y devuelve solo datos publicos del
     * comercio. Acepta el token puro o el contenido EUREKABANK|PAY|token.
     */
    public CodigoQRDTO validarQR(String tokenJwt, String contenido) throws TransaccionExcepcion {
        validarToken(tokenJwt);
        String tokenQR = normalizarToken(contenido);
        if (tokenQR == null) {
            throw error("CAMPO_REQUERIDO", "El token del codigo QR es obligatorio.", "token");
        }
        try {
            CodigoQRDTO q = codigoQRDAO.obtenerPorToken(tokenQR);
            if (q == null) {
                throw error("QR_NO_ENCONTRADO", "El codigo QR no existe o no fue emitido por EurekaBank.", "token");
            }
            if (!"ACTIVO".equalsIgnoreCase(q.getQrEstado())) {
                throw error("QR_INACTIVO", "El codigo QR se encuentra inactivo.", "token");
            }
            if (q.getQrExpiraEn() != null && !q.getQrExpiraEn().isAfter(LocalDateTime.now())) {
                throw error("QR_EXPIRADO", "El codigo QR se encuentra expirado.", "token");
            }
            EstablecimientoDTO e = establecimientoDAO.obtenerPorId(q.getEstablecimientoId());
            if (e == null) {
                throw error("ESTABLECIMIENTO_NO_ENCONTRADO", "El establecimiento del QR no existe.", "token");
            }
            if (!"ACTIVO".equalsIgnoreCase(e.getEstablecimientoEstado())) {
                throw error("ESTABLECIMIENTO_INACTIVO", "El establecimiento se encuentra inactivo.", "token");
            }
            q.setEstablecimientoNombre(e.getEstablecimientoNombre());
            q.setCuentaReceptoraEnmascarada(enmascarar(e.getCuentaReceptoraNumero()));
            return q;
        } catch (TransaccionExcepcion ex) {
            throw ex;
        } catch (SQLException ex) {
            throw error("ERROR_BASE_DATOS", "No se pudo validar el codigo QR.", ex.getMessage(), ex);
        }
    }

    public CodigoQRDTO validarCodigo(String qrId) throws SQLException {
        CodigoQRDTO q = codigoQRDAO.obtenerPorId(qrId);
        if (q == null) {
            return null;
        }
        EstablecimientoDTO e = establecimientoDAO.obtenerPorId(q.getEstablecimientoId());
        if (e != null) {
            q.setEstablecimientoNombre(e.getEstablecimientoNombre());
            q.setCuentaReceptoraEnmascarada(enmascarar(e.getCuentaReceptoraNumero()));
        }
        q.setContenido(PREFIJO_QR + q.getQrToken());
        return q;
    }

    public byte[] generarImagen(String tokenJwt, String qrId) throws TransaccionExcepcion {
        Claims claims = validarToken(tokenJwt);
        exigirAdmin(claims);
        try {
            CodigoQRDTO q = codigoQRDAO.obtenerPorId(qrId);
            if (q == null) {
                throw error("QR_NO_ENCONTRADO", "El codigo QR indicado no existe.", "qrId");
            }
            if (!"ACTIVO".equalsIgnoreCase(q.getQrEstado())) {
                throw error("QR_INACTIVO", "El codigo QR se encuentra inactivo.", "qrId");
            }
            return new QRGenerator().generarQR(PREFIJO_QR + q.getQrToken());
        } catch (TransaccionExcepcion ex) {
            throw ex;
        } catch (SQLException ex) {
            throw error("ERROR_BASE_DATOS", "No se pudo leer el codigo QR.", ex.getMessage(), ex);
        } catch (RuntimeException ex) {
            throw error("QR_GENERACION_FALLIDA", "No se pudo generar la imagen del codigo QR.", ex.getMessage(), ex);
        }
    }

    public String normalizarToken(String contenido) {
        String valor = texto(contenido);
        if (valor == null) {
            return null;
        }
        if (valor.regionMatches(true, 0, PREFIJO_QR, 0, PREFIJO_QR.length())) {
            valor = valor.substring(PREFIJO_QR.length()).trim();
        }
        return valor.isBlank() ? null : valor;
    }

    private String enmascarar(String numero) {
        if (numero == null || numero.length() <= 4) {
            return numero;
        }
        return "****" + numero.substring(numero.length() - 4);
    }

    private String texto(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    private TransaccionExcepcion error(String codigo, String mensaje, String campo) {
        return new TransaccionExcepcion(mensaje, new RespuestaError(codigo, mensaje, campo));
    }

    private TransaccionExcepcion error(String codigo, String mensaje, String detalle, Throwable causa) {
        return new TransaccionExcepcion(mensaje, new RespuestaError(codigo, mensaje, detalle), causa);
    }
}
