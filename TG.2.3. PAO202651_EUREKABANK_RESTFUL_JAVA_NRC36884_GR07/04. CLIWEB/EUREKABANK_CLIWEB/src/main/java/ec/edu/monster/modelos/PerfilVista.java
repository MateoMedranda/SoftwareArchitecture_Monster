package ec.edu.monster.modelos;

/**
 * Datos de consulta del perfil bancario; no expone credenciales.
 */
public record PerfilVista(String nombre, String usuario, String telefono) implements java.io.Serializable {

}
