package ec.edu.monster.ticketprem.service;

import ec.edu.monster.ticketprem.config.PasswordService;
import ec.edu.monster.ticketprem.config.TxService;
import ec.edu.monster.ticketprem.dao.AsientoDao;
import ec.edu.monster.ticketprem.dao.ClienteDao;
import ec.edu.monster.ticketprem.dao.EstadioDao;
import ec.edu.monster.ticketprem.dao.LocalidadDao;
import ec.edu.monster.ticketprem.dao.PaisDao;
import ec.edu.monster.ticketprem.dao.PartidoDao;
import ec.edu.monster.ticketprem.exception.ResourceNotFoundException;
import ec.edu.monster.ticketprem.model.Asiento;
import ec.edu.monster.ticketprem.model.Cliente;
import ec.edu.monster.ticketprem.model.Estadio;
import ec.edu.monster.ticketprem.model.Localidad;
import ec.edu.monster.ticketprem.model.Pais;
import ec.edu.monster.ticketprem.model.Partido;
import ec.edu.monster.ticketprem.web.dto.AsientoResponse;
import ec.edu.monster.ticketprem.web.dto.ClienteRequest;
import ec.edu.monster.ticketprem.web.dto.ClienteResponse;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class CatalogoService {

    @Inject
    PaisDao paisDao;

    @Inject
    EstadioDao estadioDao;

    @Inject
    LocalidadDao localidadDao;

    @Inject
    PartidoDao partidoDao;

    @Inject
    ClienteDao clienteDao;

    @Inject
    AsientoDao asientoDao;

    @Inject
    TxService tx;

    @Inject
    PasswordService passwordService;

    // ============================ Paises ============================

    public List<Pais> listarPaises() {
        return paisDao.findAll();
    }

    public Pais obtenerPais(String codigo) {
        return paisDao.findById(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Pais no encontrado: " + codigo));
    }

    public Pais crearPais(Pais pais) {
        requireText(pais.getCodigo(), "El codigo del pais es obligatorio.");
        requireText(pais.getNombre(), "El nombre del pais es obligatorio.");
        if (paisDao.existsById(pais.getCodigo())) {
            throw new IllegalStateException("Ya existe un pais con codigo " + pais.getCodigo());
        }
        return tx.inTransaction(() -> paisDao.save(pais));
    }

    public Pais actualizarPais(String codigo, Pais pais) {
        obtenerPais(codigo);
        pais.setCodigo(codigo);
        return tx.inTransaction(() -> paisDao.save(pais));
    }

    public void eliminarPais(String codigo) {
        tx.inTransaction(() -> paisDao.delete(obtenerPais(codigo)));
    }

    // ============================ Estadios ============================

    public List<Estadio> listarEstadios() {
        return estadioDao.findAll();
    }

    public List<Estadio> listarEstadiosPorPais(String paisCodigo) {
        return estadioDao.findByPais(paisCodigo);
    }

    public Estadio obtenerEstadio(String codigo) {
        return estadioDao.findById(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Estadio no encontrado: " + codigo));
    }

    public Estadio crearEstadio(Estadio estadio) {
        requireText(estadio.getCodigo(), "El codigo del estadio es obligatorio.");
        requireText(estadio.getNombre(), "El nombre del estadio es obligatorio.");
        obtenerPais(estadio.getPaisCodigo());
        if (estadioDao.existsById(estadio.getCodigo())) {
            throw new IllegalStateException("Ya existe un estadio con codigo " + estadio.getCodigo());
        }
        return tx.inTransaction(() -> estadioDao.save(estadio));
    }

    public Estadio actualizarEstadio(String codigo, Estadio estadio) {
        obtenerEstadio(codigo);
        obtenerPais(estadio.getPaisCodigo());
        estadio.setCodigo(codigo);
        return tx.inTransaction(() -> estadioDao.save(estadio));
    }

    public void eliminarEstadio(String codigo) {
        tx.inTransaction(() -> estadioDao.delete(obtenerEstadio(codigo)));
    }

    // ============================ Localidades ============================

    public List<Localidad> listarLocalidades() {
        return localidadDao.findAll();
    }

    public List<Localidad> listarLocalidadesPorEstadio(String estadioCodigo) {
        return localidadDao.findByEstadio(estadioCodigo);
    }

    public Localidad obtenerLocalidad(String codigo) {
        return localidadDao.findById(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Localidad no encontrada: " + codigo));
    }

    public Localidad crearLocalidad(Localidad localidad) {
        requireText(localidad.getCodigo(), "El codigo de la localidad es obligatorio.");
        obtenerEstadio(localidad.getEstadioCodigo());
        if (localidadDao.existsById(localidad.getCodigo())) {
            throw new IllegalStateException("Ya existe una localidad con codigo " + localidad.getCodigo());
        }
        return tx.inTransaction(() -> localidadDao.save(localidad));
    }

    public Localidad actualizarLocalidad(String codigo, Localidad localidad) {
        obtenerLocalidad(codigo);
        obtenerEstadio(localidad.getEstadioCodigo());
        localidad.setCodigo(codigo);
        return tx.inTransaction(() -> localidadDao.save(localidad));
    }

    public void eliminarLocalidad(String codigo) {
        tx.inTransaction(() -> localidadDao.delete(obtenerLocalidad(codigo)));
    }

    // ============================ Partidos ============================

    public List<Partido> listarPartidos() {
        return partidoDao.findAll();
    }

    public List<Partido> listarPartidosDisponibles() {
        return partidoDao.findDisponibles(LocalDateTime.now());
    }

    public Partido obtenerPartido(String codigo) {
        return partidoDao.findById(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("Partido no encontrado: " + codigo));
    }

    public Partido crearPartido(Partido partido) {
        requireText(partido.getCodigo(), "El codigo del partido es obligatorio.");
        obtenerEstadio(partido.getEstadioCodigo());
        if (partidoDao.existsById(partido.getCodigo())) {
            throw new IllegalStateException("Ya existe un partido con codigo " + partido.getCodigo());
        }
        return tx.inTransaction(() -> partidoDao.save(partido));
    }

    public Partido actualizarPartido(String codigo, Partido partido) {
        obtenerPartido(codigo);
        obtenerEstadio(partido.getEstadioCodigo());
        partido.setCodigo(codigo);
        return tx.inTransaction(() -> partidoDao.save(partido));
    }

    public void eliminarPartido(String codigo) {
        tx.inTransaction(() -> partidoDao.delete(obtenerPartido(codigo)));
    }

    // ============================ Asientos ============================

    public List<AsientoResponse> listarAsientos(String partidoCodigo, String estado) {
        obtenerPartido(partidoCodigo);
        List<Asiento> asientos = (estado == null || estado.isBlank())
                ? asientoDao.findByPartido(partidoCodigo)
                : asientoDao.findByPartidoAndEstado(partidoCodigo, estado.toUpperCase());
        return asientos.stream().map(this::toAsientoResponse).toList();
    }

    public List<AsientoResponse> listarAsientosPorLocalidad(String partidoCodigo, String localidadCodigo) {
        obtenerPartido(partidoCodigo);
        obtenerLocalidad(localidadCodigo);
        return asientoDao.findByPartidoAndLocalidad(partidoCodigo, localidadCodigo).stream()
                .map(this::toAsientoResponse)
                .toList();
    }

    // ============================ Clientes ============================

    public List<ClienteResponse> listarClientes() {
        return clienteDao.findAll().stream().map(this::toClienteResponse).toList();
    }

    public ClienteResponse obtenerCliente(String cedula) {
        return toClienteResponse(buscarCliente(cedula));
    }

    public Cliente buscarCliente(String cedula) {
        return clienteDao.findById(cedula)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado: " + cedula));
    }

    public ClienteResponse crearCliente(ClienteRequest request) {
        requireText(request.cedula(), "La cedula del cliente es obligatoria.");
        requireText(request.nombre(), "El nombre del cliente es obligatorio.");
        requireText(request.apellido(), "El apellido del cliente es obligatorio.");
        if (request.fechaNacimiento() == null) {
            throw new IllegalArgumentException("La fecha de nacimiento es obligatoria.");
        }
        if (clienteDao.existsById(request.cedula())) {
            throw new IllegalStateException("Ya existe un cliente con cedula " + request.cedula());
        }
        Cliente cliente = new Cliente();
        applyCliente(cliente, request, true);
        Cliente saved = tx.inTransaction(() -> clienteDao.save(cliente));
        return toClienteResponse(saved);
    }

    public ClienteResponse actualizarCliente(String cedula, ClienteRequest request) {
        Cliente cliente = buscarCliente(cedula);
        applyCliente(cliente, request, false);
        Cliente saved = tx.inTransaction(() -> clienteDao.save(cliente));
        return toClienteResponse(saved);
    }

    public void eliminarCliente(String cedula) {
        tx.inTransaction(() -> clienteDao.delete(buscarCliente(cedula)));
    }

    private void applyCliente(Cliente cliente, ClienteRequest request, boolean crear) {
        cliente.setCedula(crear ? request.cedula() : cliente.getCedula());
        cliente.setNombre(request.nombre());
        cliente.setApellido(request.apellido());
        if (request.fechaNacimiento() != null) {
            cliente.setFechaNacimiento(request.fechaNacimiento().atStartOfDay());
        }
        cliente.setGenero(request.genero());
        cliente.setTelefono(request.telefono());
        cliente.setEmail(request.email());
        if (request.password() != null && !request.password().isBlank()) {
            cliente.setPasswordHash(passwordService.hash(request.password()));
        } else if (crear) {
            cliente.setPasswordHash(passwordService.hash("123456"));
        }
        cliente.setRol((request.rol() == null || request.rol().isBlank()) ? "CLIENTE" : request.rol());
    }

    private ClienteResponse toClienteResponse(Cliente c) {
        return new ClienteResponse(c.getCedula(), c.getNombre(), c.getApellido(),
                c.getFechaNacimiento(), c.getGenero(), c.getTelefono(), c.getEmail(), c.getRol());
    }

    private AsientoResponse toAsientoResponse(Asiento a) {
        Localidad localidad = localidadDao.findById(a.getLocalidadCodigo()).orElse(null);
        return new AsientoResponse(a.getCodigo(), a.getFila(), a.getNumero(), a.getEstado(),
                a.getLocalidadCodigo(),
                localidad == null ? null : localidad.getDescripcion(),
                localidad == null ? null : localidad.getPrecioBase());
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
