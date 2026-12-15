package ec.edu.monster.fedfutbol.service;

import ec.edu.monster.fedfutbol.config.TxService;
import ec.edu.monster.fedfutbol.dao.AsientoPartidoDao;
import ec.edu.monster.fedfutbol.dao.LocalidadPartidoDao;
import ec.edu.monster.fedfutbol.dao.PartidoFutbolDao;
import ec.edu.monster.fedfutbol.exception.ResourceNotFoundException;
import ec.edu.monster.fedfutbol.model.LocalidadPartido;
import ec.edu.monster.fedfutbol.model.PartidoFutbol;
import ec.edu.monster.fedfutbol.web.dto.AsientoResponse;
import ec.edu.monster.fedfutbol.web.dto.LocalidadResponse;
import ec.edu.monster.fedfutbol.web.dto.PartidoResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class PartidoService {

    @Inject
    PartidoFutbolDao partidoDao;

    @Inject
    LocalidadPartidoDao localidadDao;

    @Inject
    AsientoPartidoDao asientoDao;

    @Inject
    TxService tx;

    public List<PartidoResponse> listarPartidosDisponibles() {
        return partidoDao.findDisponibles(LocalDateTime.now()).stream()
                .map(this::toPartidoResponse)
                .toList();
    }

    public List<PartidoResponse> listarTodos() {
        return partidoDao.findAll().stream()
                .map(this::toPartidoResponse)
                .toList();
    }

    public PartidoResponse obtenerPartido(String codigo) {
        return toPartidoResponse(buscarPartido(codigo));
    }

    public List<LocalidadResponse> listarLocalidadesDisponibles(String partidoCodigo) {
        buscarPartido(partidoCodigo);
        return localidadDao.findDisponiblesByPartido(partidoCodigo).stream()
                .map(this::toLocalidadResponse)
                .toList();
    }

    public List<LocalidadResponse> listarTodasLasLocalidades(String partidoCodigo) {
        buscarPartido(partidoCodigo);
        return localidadDao.findByPartido(partidoCodigo).stream()
                .map(this::toLocalidadResponse)
                .toList();
    }

    public LocalidadResponse decrementarDisponibilidad(String partidoCodigo,
                                                       String localidadCodigo,
                                                       int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a decrementar debe ser mayor a cero.");
        }
        return tx.inTransaction(() -> {
            buscarPartido(partidoCodigo);
            localidadDao.findByPartidoAndCodigo(partidoCodigo, localidadCodigo)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Localidad no encontrada para el partido: " + localidadCodigo));
            int actualizadas = localidadDao.decrementarDisponibilidad(localidadCodigo, cantidad);
            if (actualizadas == 0) {
                throw new IllegalStateException(
                        "Disponibilidad insuficiente para la localidad " + localidadCodigo);
            }
            return toLocalidadResponse(localidadDao.findById(localidadCodigo)
                    .orElseThrow(() -> new ResourceNotFoundException("Localidad no encontrada.")));
        });
    }

    public List<AsientoResponse> listarAsientos(String partidoCodigo, String localidadCodigo) {
        buscarPartido(partidoCodigo);
        localidadDao.findByPartidoAndCodigo(partidoCodigo, localidadCodigo)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Localidad no encontrada para el partido: " + localidadCodigo));
        return asientoDao.findByLocalidad(localidadCodigo).stream()
                .map(a -> new AsientoResponse(
                        a.getCodigoAsiento(), a.getFila(), a.getNumero(), a.getEstado(),
                        a.getLocalidadPartidoCodigo()))
                .toList();
    }

    private PartidoFutbol buscarPartido(String codigo) {
        return partidoDao.findById(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Partido no encontrado: " + codigo));
    }

    private PartidoResponse toPartidoResponse(PartidoFutbol p) {
        return new PartidoResponse(
                p.getCodigo(), p.getEquipoLocal(), p.getEquipoVisitante(),
                p.getFechaHora(), p.getEstadioCodigo());
    }

    private LocalidadResponse toLocalidadResponse(LocalidadPartido l) {
        return new LocalidadResponse(
                l.getCodigo(), l.getDescripcion(), l.getPartidoCodigo(),
                l.getCapacidad(), l.getDisponibilidad(), l.getPrecioBase());
    }
}
