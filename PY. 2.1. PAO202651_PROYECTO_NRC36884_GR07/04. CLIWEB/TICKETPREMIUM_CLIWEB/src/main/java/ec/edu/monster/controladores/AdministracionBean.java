package ec.edu.monster.controladores;
import jakarta.inject.*;import jakarta.faces.view.ViewScoped;import jakarta.annotation.PostConstruct;import java.io.Serializable;import java.util.*;import ec.edu.monster.modelos.Modelos;
@Named("adminBean")@ViewScoped public class AdministracionBean implements Serializable {
 @Inject private SesionBean sesion;private String tabla="Partidos",id,busqueda="";private boolean editando;private Map<String,Object> valores=new LinkedHashMap<>();private List<Map<String,Object>> registros=new ArrayList<>(),estadios=new ArrayList<>(),reporte=new ArrayList<>();
 public static final Map<String,List<String>> CAMPOS=Map.of("Partidos",List.of("Codigo","EquipoLocal","EquipoVisitante","FechaHora","EstadioCodigo"),"Estadios",List.of("Codigo","Nombre","Ciudad","CapacidadTotal","PaisCodigo","Latitud","Longitud"),"Localidades",List.of("Codigo","Descripcion","Capacidad","PrecioBase","EstadioCodigo"),"Clientes",List.of("Cedula","Usuario","Nombre","Apellido","FechaNacimiento","Genero","Telefono","Email"),"Paises",List.of("Codigo","Nombre","Continente"));
 @PostConstruct public void init(){cargar();}public String getTabla(){return tabla;}public void setTabla(String v){tabla=v;}public List<String> getTablas(){return List.of("Partidos","Estadios","Localidades","Clientes","Paises");}public List<String> getCampos(){return CAMPOS.get(tabla);}public List<Map<String,Object>> getRegistros(){return registros.stream().filter(r->busqueda.isBlank()||r.toString().toLowerCase(Locale.ROOT).contains(busqueda.toLowerCase(Locale.ROOT))).toList();}public List<Map<String,Object>> getEstadios(){return estadios;}public Map<String,Object> getValores(){return valores;}public boolean isEditando(){return editando;}public String getId(){return id;}public String getBusqueda(){return busqueda;}public void setBusqueda(String v){busqueda=v;}public List<Map<String,Object>> getReporte(){return reporte;}
 public void cargar(){editando=false;if(!sesion.isAdmin())return;try{registros=sesion.getApp().listar(tabla);estadios=sesion.getApp().estadios("");}catch(Exception e){Avisos.error(e);}}
 public void nuevo(){id=null;valores=new LinkedHashMap<>();for(String key:getCampos())valores.put(key,"");editando=true;}
 public void editar(Map<String,Object> r){nuevo();valores.putAll(r);id=Modelos.s(r,getCampos().get(0));}
 public void cancelar(){editando=false;}
 public void guardar(){try{sesion.getApp().guardar(tabla,id,valores);cargar();Avisos.ok("Registro guardado.");}catch(Exception e){Avisos.error(e);}}
 public void eliminar(Map<String,Object> r){try{sesion.getApp().eliminar(tabla,Modelos.s(r,getCampos().get(0)));cargar();Avisos.ok("Registro eliminado.");}catch(Exception e){Avisos.error(e);}}
 public void ventas(Map<String,Object> r){try{reporte=sesion.getApp().ventas(Modelos.s(r,"Codigo"));}catch(Exception e){Avisos.error(e);}}public void ocupacion(Map<String,Object> r){try{reporte=sesion.getApp().ocupacion(Modelos.s(r,"Codigo"));}catch(Exception e){Avisos.error(e);}}
 public List<String> getColumnasReporte(){return reporte.isEmpty()?List.of():new ArrayList<>(reporte.get(0).keySet());}
}

