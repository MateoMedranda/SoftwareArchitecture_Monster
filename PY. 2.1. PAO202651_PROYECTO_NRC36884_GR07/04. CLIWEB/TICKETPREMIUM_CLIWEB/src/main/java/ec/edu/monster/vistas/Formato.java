package ec.edu.monster.vistas;
import jakarta.inject.Named;import jakarta.enterprise.context.ApplicationScoped;import ec.edu.monster.modelos.*;import java.util.*;
@Named("formato")@ApplicationScoped public class Formato {
 public String dinero(Object n){return Modelos.dinero(n);}public String fecha(String n){return Modelos.fecha(n);}public String bandera(String nombre){String codigo=Banderas.codigo(nombre);return codigo==null?"":codigo+".png";}public boolean tieneBandera(String nombre){return Banderas.codigo(nombre)!=null;}
 public String texto(Map<String,Object> row,String key){return Modelos.s(row,key);}public Object valor(Map<String,Object> row,String key){return Modelos.valor(row,key);}
}

