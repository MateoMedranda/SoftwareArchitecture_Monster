package ec.edu.monster.ticketprem.service;

import ec.edu.monster.ticketprem.config.TxService;
import ec.edu.monster.ticketprem.dao.AsientoDao;
import ec.edu.monster.ticketprem.dao.ClienteDao;
import ec.edu.monster.ticketprem.dao.DetalleFacturaDao;
import ec.edu.monster.ticketprem.dao.FacturaDao;
import ec.edu.monster.ticketprem.dao.LocalidadDao;
import ec.edu.monster.ticketprem.dao.PartidoDao;
import ec.edu.monster.ticketprem.exception.ResourceNotFoundException;
import ec.edu.monster.ticketprem.model.Asiento;
import ec.edu.monster.ticketprem.model.Cliente;
import ec.edu.monster.ticketprem.model.DetalleFactura;
import ec.edu.monster.ticketprem.model.Factura;
import ec.edu.monster.ticketprem.model.Localidad;
import ec.edu.monster.ticketprem.model.Partido;
import ec.edu.monster.ticketprem.web.dto.CreditoResponse;
import ec.edu.monster.ticketprem.web.dto.DetalleFacturaResponse;
import ec.edu.monster.ticketprem.web.dto.EvaluacionCreditoResponse;
import ec.edu.monster.ticketprem.web.dto.FacturaRequest;
import ec.edu.monster.ticketprem.web.dto.FacturaResponse;
import ec.edu.monster.ticketprem.web.dto.ReporteLocalidadResponse;
import ec.edu.monster.ticketprem.web.dto.ReportePartidoResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

@ApplicationScoped
public class FacturacionService {

    private static final Logger LOG = Logger.getLogger(FacturacionService.class.getName());
    private static final BigDecimal DESCUENTO_EFECTIVO = new BigDecimal("0.12");
    private static final BigDecimal IVA = new BigDecimal("0.15");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Inject
    ClienteDao clienteDao;

    @Inject
    AsientoDao asientoDao;

    @Inject
    LocalidadDao localidadDao;

    @Inject
    PartidoDao partidoDao;

    @Inject
    FacturaDao facturaDao;

    @Inject
    DetalleFacturaDao detalleFacturaDao;

    @Inject
    CreditoService creditoService;

    @Inject
    FifaClient fifaClient;

    @Inject
    TxService tx;

    public FacturaResponse crearFactura(FacturaRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("La factura es obligatoria.");
        }
        if (request.clienteCedula() == null || request.clienteCedula().isBlank()) {
            throw new IllegalArgumentException("La cedula del cliente es obligatoria.");
        }
        if (request.asientos() == null || request.asientos().isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar al menos un asiento.");
        }
        String metodoPago = request.metodoPago() == null ? "" : request.metodoPago().trim().toUpperCase();
        if (!"EFECTIVO".equals(metodoPago) && !"CREDITO".equals(metodoPago)
                && !"QR".equals(metodoPago)) {
            throw new IllegalArgumentException("El metodo de pago debe ser EFECTIVO, CREDITO o QR.");
        }

        Cliente cliente = clienteDao.findById(request.clienteCedula())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Cliente no encontrado: " + request.clienteCedula()));

        Set<String> codigos = new LinkedHashSet<>(request.asientos());
        if (codigos.size() != request.asientos().size()) {
            throw new IllegalArgumentException("La lista de asientos contiene duplicados.");
        }

        List<Asiento> asientos = new ArrayList<>();
        Map<String, Localidad> localidades = new LinkedHashMap<>();
        for (String codigo : codigos) {
            Asiento asiento = asientoDao.findById(codigo)
                    .orElseThrow(() -> new ResourceNotFoundException("Asiento no encontrado: " + codigo));
            if (!"LIBRE".equalsIgnoreCase(asiento.getEstado())) {
                throw new IllegalStateException("El asiento " + codigo + " no está libre.");
            }
            Localidad localidad = localidadDao.findById(asiento.getLocalidadCodigo())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Localidad no encontrada para el asiento " + codigo));
            asientos.add(asiento);
            localidades.put(codigo, localidad);
        }

        BigDecimal subtotal = asientos.stream()
                .map(a -> localidades.get(a.getCodigo()).getPrecioBase())
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuento = "EFECTIVO".equals(metodoPago)
                ? subtotal.multiply(DESCUENTO_EFECTIVO).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2);
        BigDecimal baseImponible = subtotal.subtract(descuento);
        BigDecimal iva = baseImponible.multiply(IVA).setScale(2, RoundingMode.HALF_UP);
        BigDecimal total = baseImponible.add(iva).setScale(2, RoundingMode.HALF_UP);

        int plazoMeses = request.plazoMeses() == null ? 6 : request.plazoMeses();
        if ("CREDITO".equals(metodoPago)) {
            EvaluacionCreditoResponse evaluacion = creditoService.evaluar(cliente.getCedula());
            if (!evaluacion.sujetoCredito()) {
                throw new IllegalArgumentException("El cliente no es sujeto de credito: "
                        + String.join(" ", evaluacion.observaciones()));
            }
            if (total.compareTo(evaluacion.montoMaximoAprobado()) > 0) {
                throw new IllegalArgumentException("El total de la factura supera el cupo aprobado de "
                        + evaluacion.montoMaximoAprobado());
            }
        }

        String numero = generarNumeroFactura();
        Factura factura = new Factura();
        factura.setNumero(numero);
        factura.setFecha(LocalDateTime.now());
        factura.setSubtotal(subtotal);
        factura.setDescuento(descuento);
        factura.setIva(iva);
        factura.setTotal(total);
        factura.setMetodoPago("QR".equals(metodoPago) ? "QR_PENDIENTE" : metodoPago);
        factura.setClienteCedula(cliente.getCedula());

        CreditoResponse credito = tx.inTransaction(() -> {
            facturaDao.save(factura);
            for (Asiento asiento : asientos) {
                DetalleFactura detalle = new DetalleFactura();
                detalle.setFacturaNumero(numero);
                detalle.setAsientoCodigo(asiento.getCodigo());
                detalle.setPrecioUnitario(localidades.get(asiento.getCodigo()).getPrecioBase());
                detalleFacturaDao.save(detalle);

                asiento.setEstado("QR".equals(metodoPago) ? "RESERVADO" : "VENDIDO");
                asiento.setTimestampReserva(LocalDateTime.now());
                asientoDao.save(asiento);
            }
            if ("CREDITO".equals(metodoPago)) {
                return creditoService.guardarCredito(cliente.getCedula(), total, plazoMeses);
            }
            return null;
        });

        if (!"QR".equals(metodoPago)) {
            for (Asiento asiento : asientos) {
                Localidad localidad = localidades.get(asiento.getCodigo());
                boolean actualizada = fifaClient.decrementarPorDescripcion(
                        asiento.getPartidoCodigo(), localidad.getDescripcion(), 1);
                if (!actualizada) {
                    LOG.warning("Factura " + numero + ": no se pudo sincronizar la disponibilidad con FedFutbol.");
                }
            }
        }

        return toFacturaResponse(factura, detalleFacturaDao.findByFactura(numero), credito);
    }

    public List<FacturaResponse> listarFacturas() {
        return facturaDao.findAllOrderByFechaDesc().stream()
                .map(f -> toFacturaResponse(f, detalleFacturaDao.findByFactura(f.getNumero()), null))
                .toList();
    }

    public List<FacturaResponse> listarFacturasPorCliente(String cedula) {
        return facturaDao.findByCliente(cedula).stream()
                .map(f -> toFacturaResponse(f, detalleFacturaDao.findByFactura(f.getNumero()), null))
                .toList();
    }

    public FacturaResponse obtenerFactura(String numero) {
        Factura factura = facturaDao.findById(numero)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada: " + numero));
        return toFacturaResponse(factura, detalleFacturaDao.findByFactura(numero), null);
    }

    public void confirmarPagoQr(String numero) {
        Factura factura = facturaDao.findById(numero)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada: " + numero));
        if (!"QR_PENDIENTE".equals(factura.getMetodoPago())) {
            throw new IllegalStateException("La factura no tiene un pago QR pendiente.");
        }
        List<DetalleFactura> detalles = detalleFacturaDao.findByFactura(numero);
        List<Asiento> asientos = detalles.stream().map(d -> asientoDao.findById(d.getAsientoCodigo())
                .orElseThrow(() -> new ResourceNotFoundException("Asiento no encontrado: " + d.getAsientoCodigo())))
                .toList();
        tx.inTransaction(() -> {
            factura.setMetodoPago("QR");
            facturaDao.save(factura);
            for (Asiento asiento : asientos) {
                asiento.setEstado("VENDIDO");
                asiento.setTimestampReserva(LocalDateTime.now());
                asientoDao.save(asiento);
            }
        });
        for (Asiento asiento : asientos) {
            Localidad localidad = localidadDao.findById(asiento.getLocalidadCodigo()).orElse(null);
            if (localidad != null && !fifaClient.decrementarPorDescripcion(
                    asiento.getPartidoCodigo(), localidad.getDescripcion(), 1)) {
                LOG.warning("Factura " + numero + ": no se pudo sincronizar la disponibilidad con FedFutbol.");
            }
        }
    }

    public void expirarPagoQr(String numero) {
        Factura factura = facturaDao.findById(numero)
                .orElseThrow(() -> new ResourceNotFoundException("Factura no encontrada: " + numero));
        if (!"QR_PENDIENTE".equals(factura.getMetodoPago())) return;
        List<DetalleFactura> detalles = detalleFacturaDao.findByFactura(numero);
        tx.inTransaction(() -> {
            factura.setMetodoPago("QR_EXPIRADO");
            facturaDao.save(factura);
            for (DetalleFactura detalle : detalles) {
                asientoDao.findById(detalle.getAsientoCodigo()).ifPresent(asiento -> {
                    if ("RESERVADO".equals(asiento.getEstado())) {
                        asiento.setEstado("LIBRE");
                        asiento.setTimestampReserva(null);
                        asientoDao.save(asiento);
                    }
                });
            }
        });
    }

    public ReportePartidoResponse reportePartido(String partidoCodigo) {
        Partido partido = partidoDao.findById(partidoCodigo)
                .orElseThrow(() -> new ResourceNotFoundException("Partido no encontrado: " + partidoCodigo));
        List<ReporteLocalidadResponse> localidades = new ArrayList<>();
        long totalVendidos = 0;
        BigDecimal totalRecaudado = BigDecimal.ZERO;
        List<Object[]> filas = detalleFacturaDao.resumenVentasPorPartido(partidoCodigo);
        for (Object[] fila : filas) {
            long vendidos = ((Number) fila[3]).longValue();
            BigDecimal total = (BigDecimal) fila[4];
            localidades.add(new ReporteLocalidadResponse(
                    (String) fila[1], (String) fila[2], vendidos, total));
            totalVendidos += vendidos;
            totalRecaudado = totalRecaudado.add(total);
        }
        return new ReportePartidoResponse(partido.getCodigo(), partido.getEquipoLocal(),
                partido.getEquipoVisitante(), totalVendidos,
                totalRecaudado.setScale(2, RoundingMode.HALF_UP), localidades);
    }

    private FacturaResponse toFacturaResponse(Factura factura, List<DetalleFactura> detalles,
                                              CreditoResponse credito) {
        List<DetalleFacturaResponse> detalleResponses = detalles.stream()
                .map(d -> {
                    Asiento asiento = asientoDao.findById(d.getAsientoCodigo()).orElse(null);
                    Localidad localidad = asiento == null ? null
                            : localidadDao.findById(asiento.getLocalidadCodigo()).orElse(null);
                    return new DetalleFacturaResponse(d.getAsientoCodigo(),
                            asiento == null ? null : asiento.getLocalidadCodigo(),
                            localidad == null ? null : localidad.getDescripcion(),
                            d.getPrecioUnitario());
                })
                .toList();
        return new FacturaResponse(factura.getNumero(), factura.getFecha(), factura.getClienteCedula(),
                factura.getMetodoPago(), factura.getSubtotal(), factura.getDescuento(),
                factura.getIva(), factura.getTotal(), detalleResponses, credito);
    }

    private String generarNumeroFactura() {
        return "FAC-" + LocalDateTime.now().format(FORMATO_FECHA) + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
    }
}
