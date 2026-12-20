package ec.edu.monster.modelos.DAO;
import java.sql.*;import java.util.*;import java.math.BigDecimal;
public class BaseDAO {
 public static List<Map<String,Object>> listar(Connection c,String sql,Object... args){try(PreparedStatement q=preparar(c,sql,args);ResultSet r=q.executeQuery()){var rows=new ArrayList<Map<String,Object>>();var m=r.getMetaData();while(r.next()){Map<String,Object> row=new LinkedHashMap<>();for(int i=1;i<=m.getColumnCount();i++){Object value=r.getObject(i);if(value instanceof Timestamp t)value=t.toLocalDateTime().toString();else if(value instanceof java.sql.Date d)value=d.toLocalDate().toString();row.put(m.getColumnLabel(i),value);}rows.add(row);}return rows;}catch(SQLException e){throw new PersistenciaException(e);}}
 public static Map<String,Object> uno(Connection c,String sql,Object...args){var rows=listar(c,sql,args);return rows.isEmpty()?null:rows.get(0);}
 public static int ejecutar(Connection c,String sql,Object...args){try(var q=preparar(c,sql,args)){return q.executeUpdate();}catch(SQLException e){throw new PersistenciaException(e);}}
 public static long insertar(Connection c,String sql,Object...args){try(var q=c.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){parametros(q,args);q.executeUpdate();try(var r=q.getGeneratedKeys()){if(!r.next())throw new SQLException("No se generó identificador");return r.getLong(1);}}catch(SQLException e){throw new PersistenciaException(e);}}
 public static PreparedStatement preparar(Connection c,String sql,Object...args)throws SQLException{var q=c.prepareStatement(sql);parametros(q,args);q.setQueryTimeout(25);return q;}
 private static void parametros(PreparedStatement q,Object[] args)throws SQLException{for(int i=0;i<args.length;i++)q.setObject(i+1,args[i]);}
 public static BigDecimal dinero(Object o){return o==null?BigDecimal.ZERO:new BigDecimal(o.toString());}
 public static final class PersistenciaException extends RuntimeException{public final String estado;public PersistenciaException(SQLException e){super("Operación de datos no disponible",e);estado=e.getSQLState();}}
}

