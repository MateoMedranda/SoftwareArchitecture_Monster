package ec.edu.monster.modelos.DAO;

import ec.edu.monster.conexion.ConexionBDD;
import ec.edu.monster.modelos.DTO.PagoDTO;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso JDBC a la tabla PAGO y su comprobante.
 */
@Stateless
public class PagoDAO {

    @EJB
    private ConexionBDD conexionBDD;

    public void insertar(Connection con, PagoDTO p) throws SQLException {
        String sql = "INSERT INTO PAGO "
                + "(PAGO_ID,PAGO_REFERENCIA,USUARIO_ID,CUENTA_ORIGEN_ID,ESTABLECIMIENTO_ID,"
                + "QR_ID,PAGO_IMPORTE,PAGO_MONEDA,PAGO_ESTADO,PAGO_CLAVE_IDEMPOTENCIA,"
                + "PAGO_FECHA_PAGO,PAGO_CREADO_EN) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, p.getPagoId());
            ps.setString(2, p.getPagoReferencia());
            ps.setString(3, p.getUsuarioId());
            ps.setString(4, p.getCuentaOrigenId());
            ps.setString(5, p.getEstablecimientoId());
            ps.setString(6, p.getQrId());
            ps.setBigDecimal(7, p.getPagoImporte());
            ps.setString(8, p.getPagoMoneda());
            ps.setString(9, p.getPagoEstado());
            ps.setString(10, p.getPagoClaveIdempotencia());
            ps.setTimestamp(11, p.getPagoFechaPago() == null ? null : Timestamp.valueOf(p.getPagoFechaPago()));
            ps.setTimestamp(12, Timestamp.valueOf(p.getPagoCreadoEn()));
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo registrar el pago " + p.getPagoReferencia());
            }
        }
    }

    public PagoDTO obtenerPorId(String id) throws SQLException {
        return obtenerUno(" WHERE p.PAGO_ID=?", id);
    }

    public PagoDTO obtenerPorClaveIdempotencia(String clave) throws SQLException {
        return obtenerUno(" WHERE p.PAGO_CLAVE_IDEMPOTENCIA=?", clave);
    }

    public PagoDTO obtenerPorIdParaActualizar(Connection con, String id) throws SQLException {
        String sql = consulta() + " WHERE p.PAGO_ID=? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<PagoDTO> listarTodos() throws SQLException {
        List<PagoDTO> lista = new ArrayList<>();
        String sql = consulta() + " ORDER BY p.PAGO_CREADO_EN DESC";
        try (Connection con = conexionBDD.getConexion();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<PagoDTO> listarPorUsuario(String usuarioId) throws SQLException {
        return listar(" WHERE p.USUARIO_ID=? ORDER BY p.PAGO_CREADO_EN DESC", usuarioId);
    }

    public List<PagoDTO> listarPorEstablecimiento(String establecimientoId) throws SQLException {
        return listar(" WHERE p.ESTABLECIMIENTO_ID=? ORDER BY p.PAGO_CREADO_EN DESC", establecimientoId);
    }

    public void actualizarEstado(Connection con, String id, String estado) throws SQLException {
        String sql = "UPDATE PAGO SET PAGO_ESTADO=? WHERE PAGO_ID=?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setString(2, id);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo actualizar el estado del pago " + id);
            }
        }
    }

    private PagoDTO obtenerUno(String filtro, String valor) throws SQLException {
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

    private List<PagoDTO> listar(String filtro, String valor) throws SQLException {
        List<PagoDTO> lista = new ArrayList<>();
        String sql = consulta() + filtro;
        try (Connection con = conexionBDD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    private String consulta() {
        return "SELECT p.PAGO_ID,p.PAGO_REFERENCIA,p.USUARIO_ID,p.CUENTA_ORIGEN_ID,"
                + "p.ESTABLECIMIENTO_ID,p.QR_ID,p.PAGO_IMPORTE,p.PAGO_MONEDA,p.PAGO_ESTADO,"
                + "p.PAGO_CLAVE_IDEMPOTENCIA,p.PAGO_FECHA_PAGO,p.PAGO_CREADO_EN,"
                + "e.ESTABLECIMIENTO_NOMBRE,c.CUENTA_NUMERO FROM PAGO p "
                + "LEFT JOIN ESTABLECIMIENTO e ON e.ESTABLECIMIENTO_ID=p.ESTABLECIMIENTO_ID "
                + "LEFT JOIN CUENTA c ON c.CUENTA_ID=p.CUENTA_ORIGEN_ID";
    }

    private PagoDTO mapear(ResultSet rs) throws SQLException {
        PagoDTO p = new PagoDTO();
        p.setPagoId(rs.getString("PAGO_ID"));
        p.setPagoReferencia(rs.getString("PAGO_REFERENCIA"));
        p.setUsuarioId(rs.getString("USUARIO_ID"));
        p.setCuentaOrigenId(rs.getString("CUENTA_ORIGEN_ID"));
        p.setCuentaOrigenNumero(rs.getString("CUENTA_NUMERO"));
        p.setEstablecimientoId(rs.getString("ESTABLECIMIENTO_ID"));
        p.setEstablecimientoNombre(rs.getString("ESTABLECIMIENTO_NOMBRE"));
        p.setQrId(rs.getString("QR_ID"));
        p.setPagoImporte(rs.getBigDecimal("PAGO_IMPORTE"));
        p.setPagoMoneda(rs.getString("PAGO_MONEDA"));
        p.setPagoEstado(rs.getString("PAGO_ESTADO"));
        p.setPagoClaveIdempotencia(rs.getString("PAGO_CLAVE_IDEMPOTENCIA"));
        Timestamp fechaPago = rs.getTimestamp("PAGO_FECHA_PAGO");
        p.setPagoFechaPago(fechaPago == null ? null : fechaPago.toLocalDateTime());
        Timestamp creado = rs.getTimestamp("PAGO_CREADO_EN");
        p.setPagoCreadoEn(creado == null ? null : creado.toLocalDateTime());
        return p;
    }
}
