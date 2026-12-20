package ec.edu.monster.modelos.DAO;
import java.sql.*;import java.util.*;
public final class UsuarioDAO extends BaseDAO {
 public Map<String,Object> buscar(Connection c,String usuario){return uno(c,"SELECT * FROM Clientes WHERE Usuario=?",usuario);}
 public Map<String,Object> sesion(Connection c,String hash){return uno(c,"SELECT cl.Cedula,cl.Usuario,cl.Nombre,cl.Apellido,cl.Rol FROM Sesiones s JOIN Clientes cl ON cl.Cedula=s.Cedula WHERE s.TokenHash=? AND s.Expira>UTC_TIMESTAMP(6)",hash);}
 public String siguiente(Connection c){int max=0;for(var row:listar(c,"SELECT Usuario FROM Clientes WHERE Usuario LIKE 'CLIENTE%' FOR UPDATE")){try{max=Math.max(max,Integer.parseInt(row.get("Usuario").toString().substring(7)));}catch(Exception ignored){}}return "CLIENTE"+(max+1);}
}

