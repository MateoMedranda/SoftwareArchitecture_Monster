package ec.edu.monster.modelos.DAO;

import ec.edu.monster.conexion.ConexionBDD;
import ec.edu.monster.modelos.DTO.EstablecimientoDTO;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso JDBC a la tabla ESTABLECIMIENTO y su cuenta receptora.
 */
@Stateless
public class EstablecimientoDAO {

    @EJB
    private ConexionBDD conexionBDD;

    public void insertar(EstablecimientoDTO e) throws SQLException {
        String sql = "INSERT INTO ESTABLECIMIENTO "
                + "(ESTABLECIMIENTO_ID,ESTABLECIMIENTO_NOMBRE,ESTABLECIMIENTO_RUC,"
                + "ESTABLECIMIENTO_DIRECCION,ESTABLECIMIENTO_TELEFONO,ESTABLECIMIENTO_CORREO,"
                + "CUENTA_ID,ESTABLECIMIENTO_ESTADO) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection con = conexionBDD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, e.getEstablecimientoId());
            ps.setString(2, e.getEstablecimientoNombre());
            ps.setString(3, e.getEstablecimientoRuc());
            ps.setString(4, e.getEstablecimientoDireccion());
            ps.setString(5, e.getEstablecimientoTelefono());
            ps.setString(6, e.getEstablecimientoCorreo());
            ps.setString(7, e.getCuentaReceptoraId());
            ps.setString(8, e.getEstablecimientoEstado());
            ps.executeUpdate();
        }
    }

    public EstablecimientoDTO obtenerPorId(String id) throws SQLException {
        return obtenerUno(" WHERE e.ESTABLECIMIENTO_ID=?", id);
    }

    public EstablecimientoDTO obtenerPorRuc(String ruc) throws SQLException {
        return obtenerUno(" WHERE e.ESTABLECIMIENTO_RUC=?", ruc);
    }

    public EstablecimientoDTO obtenerPorCuenta(String cuentaId) throws SQLException {
        return obtenerUno(" WHERE e.CUENTA_ID=?", cuentaId);
    }

    public List<EstablecimientoDTO> listarTodos() throws SQLException {
        return listar(" ORDER BY e.ESTABLECIMIENTO_NOMBRE");
    }

    public List<EstablecimientoDTO> listarActivos() throws SQLException {
        return listar(" WHERE e.ESTABLECIMIENTO_ESTADO='ACTIVO' ORDER BY e.ESTABLECIMIENTO_NOMBRE");
    }

    public void actualizarEstado(String id, String estado) throws SQLException {
        String sql = "UPDATE ESTABLECIMIENTO SET ESTABLECIMIENTO_ESTADO=? WHERE ESTABLECIMIENTO_ID=?";
        try (Connection con = conexionBDD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setString(2, id);
            ps.executeUpdate();
        }
    }

    private EstablecimientoDTO obtenerUno(String filtro, String valor) throws SQLException {
        String sql = consulta() + filtro;
        try (Connection con = conexionBDD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    private List<EstablecimientoDTO> listar(String filtro) throws SQLException {
        List<EstablecimientoDTO> lista = new ArrayList<>();
        String sql = consulta() + filtro;
        try (Connection con = conexionBDD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private String consulta() {
        return "SELECT e.ESTABLECIMIENTO_ID,e.ESTABLECIMIENTO_NOMBRE,e.ESTABLECIMIENTO_RUC,"
                + "e.ESTABLECIMIENTO_DIRECCION,e.ESTABLECIMIENTO_TELEFONO,e.ESTABLECIMIENTO_CORREO,"
                + "e.CUENTA_ID,e.ESTABLECIMIENTO_ESTADO,e.ESTABLECIMIENTO_CREADO_EN,"
                + "c.CUENTA_NUMERO FROM ESTABLECIMIENTO e "
                + "LEFT JOIN CUENTA c ON c.CUENTA_ID=e.CUENTA_ID";
    }

    private EstablecimientoDTO mapear(ResultSet rs) throws SQLException {
        EstablecimientoDTO e = new EstablecimientoDTO();
        e.setEstablecimientoId(rs.getString("ESTABLECIMIENTO_ID"));
        e.setEstablecimientoNombre(rs.getString("ESTABLECIMIENTO_NOMBRE"));
        e.setEstablecimientoRuc(rs.getString("ESTABLECIMIENTO_RUC"));
        e.setEstablecimientoDireccion(rs.getString("ESTABLECIMIENTO_DIRECCION"));
        e.setEstablecimientoTelefono(rs.getString("ESTABLECIMIENTO_TELEFONO"));
        e.setEstablecimientoCorreo(rs.getString("ESTABLECIMIENTO_CORREO"));
        e.setCuentaReceptoraId(rs.getString("CUENTA_ID"));
        e.setCuentaReceptoraNumero(rs.getString("CUENTA_NUMERO"));
        e.setEstablecimientoEstado(rs.getString("ESTABLECIMIENTO_ESTADO"));
        Timestamp creado = rs.getTimestamp("ESTABLECIMIENTO_CREADO_EN");
        e.setEstablecimientoCreadoEn(creado == null ? null : creado.toLocalDateTime());
        return e;
    }
}
