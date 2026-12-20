package ec.edu.monster.conexion;
import ec.edu.monster.configuracion.Configuracion;import com.zaxxer.hikari.*;import java.sql.*;
public final class ConexionBDD {
 private static final class Pool{static final HikariDataSource DATA=create();static HikariDataSource create(){HikariConfig h=new HikariConfig();h.setDriverClassName("com.mysql.cj.jdbc.Driver");h.setJdbcUrl("jdbc:mysql://"+Configuracion.get("MYSQL_HOST","127.0.0.1")+":"+Configuracion.get("MYSQL_PORT","3309")+"/"+Configuracion.get("MYSQL_DATABASE","TicketPremiumDB")+"?serverTimezone=UTC&connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true&sslMode="+Configuracion.get("MYSQL_SSL_MODE","DISABLED")+"&allowPublicKeyRetrieval=true&characterEncoding=UTF-8");h.setUsername(Configuracion.get("MYSQL_USER","MONSTER"));h.setPassword(Configuracion.get("MYSQL_PASSWORD","MONSTER9"));h.setMaximumPoolSize(12);h.setMinimumIdle(1);h.setConnectionTimeout(15000);h.setConnectionInitSql("SET time_zone='+00:00'");return new HikariDataSource(h);}}
 public static Connection abrir(){try{return Pool.DATA.getConnection();}catch(SQLException e){throw new IllegalStateException("No se pudo conectar a MySQL",e);}}
 private ConexionBDD(){}
}

