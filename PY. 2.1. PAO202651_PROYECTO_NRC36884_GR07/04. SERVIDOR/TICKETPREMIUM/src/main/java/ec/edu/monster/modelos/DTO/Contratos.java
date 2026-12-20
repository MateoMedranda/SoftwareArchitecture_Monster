package ec.edu.monster.modelos.DTO;
import java.math.BigDecimal;import java.util.List;
public final class Contratos {
 public record Login(String usuario,String password){}
 public record Registro(String Cedula,String Nombre,String Apellido,String FechaNacimiento,String Genero,String Email,String Password){}
 public record Seleccion(String Asiento,String Ocupante){}
 public record Compra(String Clave,String Metodo,int Plazo,List<Seleccion> Asientos,String QrToken,String CuentaOrigen){}
 public record Reserva(List<String> Asientos){}
 public record Contenido(String Contenido){}
 public record Confirmacion(String Contenido,String CuentaOrigen){}
 public record Venta(String Cedula,Compra Compra){}
 public record Evaluacion(boolean aprobado,BigDecimal maximo,String motivo){}
}

