package ec.edu.monster.recursos;

/**
 * Cuerpo JSON para registrar un establecimiento comercial.
 */
public class SolicitudRegistroEstablecimiento {

    private String nombre;
    private String ruc;
    private String direccion;
    private String telefono;
    private String correo;
    private String cuentaReceptoraId;

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String v) {
        nombre = v;
    }

    public String getRuc() {
        return ruc;
    }

    public void setRuc(String v) {
        ruc = v;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String v) {
        direccion = v;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String v) {
        telefono = v;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String v) {
        correo = v;
    }

    public String getCuentaReceptoraId() {
        return cuentaReceptoraId;
    }

    public void setCuentaReceptoraId(String v) {
        cuentaReceptoraId = v;
    }
}
