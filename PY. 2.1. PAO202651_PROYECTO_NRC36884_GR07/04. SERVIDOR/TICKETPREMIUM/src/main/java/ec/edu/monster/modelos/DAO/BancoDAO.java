package ec.edu.monster.modelos.DAO;
import java.sql.*;import java.util.*;
public final class BancoDAO extends BaseDAO {
 public Map<String,Object> cliente(Connection c,String cedula,boolean lock){return uno(c,"SELECT * FROM BancoDB.Clientes WHERE Cedula=?"+(lock?" FOR UPDATE":""),cedula);}
 public List<Map<String,Object>> movimientos(Connection c,Object id){return listar(c,"SELECT m.Tipo,m.Monto,m.Fecha FROM BancoDB.Movimientos m JOIN BancoDB.Cuentas a ON a.Numero=m.CuentaNumero WHERE a.ClienteId=? AND m.Fecha BETWEEN UTC_TIMESTAMP(6)-INTERVAL 3 MONTH AND UTC_TIMESTAMP(6)",id);}
 public List<Map<String,Object>> cuentas(Connection c,String cedula,String receptor){return listar(c,"SELECT a.Numero,a.Tipo,a.Saldo FROM BancoDB.Cuentas a JOIN BancoDB.Clientes cl ON cl.Id=a.ClienteId WHERE cl.Cedula=? AND cl.Estado='ACTIVO' AND a.Numero<>? ORDER BY a.Numero",cedula,receptor);}
}

