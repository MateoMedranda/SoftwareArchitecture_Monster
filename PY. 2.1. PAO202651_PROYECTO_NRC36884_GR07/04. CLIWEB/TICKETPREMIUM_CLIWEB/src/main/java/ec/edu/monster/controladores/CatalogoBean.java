package ec.edu.monster.controladores;
import jakarta.inject.*;import jakarta.faces.view.ViewScoped;import jakarta.annotation.PostConstruct;import java.io.Serializable;import java.util.*;import ec.edu.monster.modelos.Modelos;
@Named("catalogoBean")@ViewScoped public class CatalogoBean implements Serializable {
 @Inject private SesionBean sesion;private String busqueda="";private List<Map<String,Object>> partidos=new ArrayList<>(),asientos=new ArrayList<>();private Map<String,Object> seleccionado;
 @PostConstruct public void init(){buscar();}public String getBusqueda(){return busqueda;}public void setBusqueda(String v){busqueda=v;}public List<Map<String,Object>> getPartidos(){return partidos;}public Map<String,Object> getSeleccionado(){return seleccionado;}
 public void buscar(){try{partidos=sesion.getApp().partidos(busqueda);seleccionado=null;}catch(Exception e){Avisos.error(e);}}
 public void seleccionar(Map<String,Object> p){try{asientos=sesion.getApp().asientos(Modelos.s(p,"Codigo"));seleccionado=p;}catch(Exception e){Avisos.error(e);}}
 public List<Map<String,Object>> getGrupos(){var map=new LinkedHashMap<String,Map<String,Object>>();for(var a:asientos)map.putIfAbsent(Modelos.s(a,"LocalidadCodigo"),a);return new ArrayList<>(map.values());}
 public List<Map<String,Object>> asientosDe(String codigo){return asientos.stream().filter(a->codigo.equals(Modelos.s(a,"LocalidadCodigo"))).toList();}
 public boolean elegido(Map<String,Object> a){return sesion.getApp().getCarrito().stream().anyMatch(i->Modelos.s(i,"Asiento").equals(Modelos.s(a,"Codigo")));}
 public void elegir(Map<String,Object> a){try{if(!sesion.isAutenticado())throw new IllegalStateException("Inicia sesión para seleccionar entradas.");var item=sesion.getApp().getCarrito().stream().filter(i->Modelos.s(i,"Asiento").equals(Modelos.s(a,"Codigo"))).findFirst();if(item.isPresent())sesion.getApp().quitar(item.get());else sesion.getApp().agregar(seleccionado,a,sesion.getNombre());}catch(Exception e){Avisos.error(e);}}
}

