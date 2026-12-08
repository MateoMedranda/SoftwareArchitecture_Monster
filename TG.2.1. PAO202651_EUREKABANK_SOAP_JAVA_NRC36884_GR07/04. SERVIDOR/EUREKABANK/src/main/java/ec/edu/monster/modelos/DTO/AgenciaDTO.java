package ec.edu.monster.modelos.DTO;

import ec.edu.monster.modelos.Agencia;
import java.math.BigDecimal;

/** Contrato JSON del catalogo publico; no expone estado ni datos internos. */
public class AgenciaDTO {
    private Long id;
    private String codigo, nombre, direccion, ciudad, provincia, telefono, horario, servicios;
    private BigDecimal latitud, longitud;

    public AgenciaDTO() { }

    public AgenciaDTO(Agencia agencia) {
        id = agencia.getId();
        codigo = agencia.getCodigo();
        nombre = agencia.getNombre();
        direccion = agencia.getDireccion();
        ciudad = agencia.getCiudad();
        provincia = agencia.getProvincia();
        telefono = agencia.getTelefono();
        horario = agencia.getHorario();
        servicios = agencia.getServicios();
        latitud = agencia.getLatitud();
        longitud = agencia.getLongitud();
    }

    public Long getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public String getCiudad() { return ciudad; }
    public String getProvincia() { return provincia; }
    public String getTelefono() { return telefono; }
    public String getHorario() { return horario; }
    public String getServicios() { return servicios; }
    public BigDecimal getLatitud() { return latitud; }
    public BigDecimal getLongitud() { return longitud; }
}
