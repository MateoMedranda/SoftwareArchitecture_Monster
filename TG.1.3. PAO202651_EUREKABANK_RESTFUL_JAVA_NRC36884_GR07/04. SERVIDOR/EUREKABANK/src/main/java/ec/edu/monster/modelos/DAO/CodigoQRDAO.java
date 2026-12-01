package ec.edu.monster.modelos.DAO;

import ec.edu.monster.conexion.ConexionBDD;
import ec.edu.monster.modelos.DTO.CodigoQRDTO;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso JDBC a la tabla CODIGO_QR.
 */
@Stateless
public class CodigoQRDAO {

    @EJB
    private ConexionBDD conexionBDD;

    public void insertar(CodigoQRDTO q) throws SQLException {
        String sql = "INSERT INTO CODIGO_QR "
                + "(QR_ID,ESTABLECIMIENTO_ID,QR_TOKEN,QR_ESTADO,QR_EXPIRA_EN) VALUES (?,?,?,?,?)";
        try (Connection con = conexionBDD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, q.getQrId());
            ps.setString(2, q.getEstablecimientoId());
            ps.setString(3, q.getQrToken());
            ps.setString(4, q.getQrEstado());
            if (q.getQrExpiraEn() == null) {
                ps.setNull(5, Types.TIMESTAMP);
            } else {
                ps.setTimestamp(5, Timestamp.valueOf(q.getQrExpiraEn()));
            }
            ps.executeUpdate();
        }
    }

    public CodigoQRDTO obtenerPorId(String id) throws SQLException {
        return obtenerUno(" WHERE q.QR_ID=?", id);
    }

    public CodigoQRDTO obtenerPorToken(String token) throws SQLException {
        return obtenerUno(" WHERE q.QR_TOKEN=?", token);
    }

    public List<CodigoQRDTO> listarPorEstablecimiento(String establecimientoId) throws SQLException {
        List<CodigoQRDTO> lista = new ArrayList<>();
        String sql = consulta() + " WHERE q.ESTABLECIMIENTO_ID=? ORDER BY q.QR_CREADO_EN DESC";
        try (Connection con = conexionBDD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, establecimientoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public void actualizarEstado(String id, String estado) throws SQLException {
        String sql = "UPDATE CODIGO_QR SET QR_ESTADO=? WHERE QR_ID=?";
        try (Connection con = conexionBDD.getConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setString(2, id);
            ps.executeUpdate();
        }
    }

    private CodigoQRDTO obtenerUno(String filtro, String valor) throws SQLException {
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

    private String consulta() {
        return "SELECT q.QR_ID,q.ESTABLECIMIENTO_ID,q.QR_TOKEN,q.QR_ESTADO,"
                + "q.QR_CREADO_EN,q.QR_EXPIRA_EN,e.ESTABLECIMIENTO_NOMBRE,"
                + "c.CUENTA_NUMERO FROM CODIGO_QR q "
                + "JOIN ESTABLECIMIENTO e ON e.ESTABLECIMIENTO_ID=q.ESTABLECIMIENTO_ID "
                + "LEFT JOIN CUENTA c ON c.CUENTA_ID=e.CUENTA_ID";
    }

    private CodigoQRDTO mapear(ResultSet rs) throws SQLException {
        CodigoQRDTO q = new CodigoQRDTO();
        q.setQrId(rs.getString("QR_ID"));
        q.setEstablecimientoId(rs.getString("ESTABLECIMIENTO_ID"));
        q.setEstablecimientoNombre(rs.getString("ESTABLECIMIENTO_NOMBRE"));
        q.setQrToken(rs.getString("QR_TOKEN"));
        q.setQrEstado(rs.getString("QR_ESTADO"));
        Timestamp creado = rs.getTimestamp("QR_CREADO_EN");
        q.setQrCreadoEn(creado == null ? null : creado.toLocalDateTime());
        Timestamp expira = rs.getTimestamp("QR_EXPIRA_EN");
        q.setQrExpiraEn(expira == null ? null : expira.toLocalDateTime());
        q.setCuentaReceptoraEnmascarada(enmascarar(rs.getString("CUENTA_NUMERO")));
        q.setContenido("EUREKABANK|PAY|" + q.getQrToken());
        return q;
    }

    private String enmascarar(String numero) {
        if (numero == null || numero.length() <= 4) {
            return numero;
        }
        return "****" + numero.substring(numero.length() - 4);
    }
}
