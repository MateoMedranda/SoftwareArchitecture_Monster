package ec.edu.monster.controladores;
import jakarta.inject.*;import jakarta.faces.view.ViewScoped;import jakarta.annotation.PostConstruct;import java.io.Serializable;import java.util.*;import java.math.*;import ec.edu.monster.modelos.Modelos;
@Named("mashupBean")@ViewScoped public class MashupBean implements Serializable {
 @Inject private SesionBean sesion;private String busqueda="",estadio="EST-012",moneda="EUR";private double lat=19.43,lon=-99.13;private BigDecimal importe=new BigDecimal("100");private List<Map<String,Object>> estadios=new ArrayList<>();private Map<String,Object> ruta=new LinkedHashMap<>(),conversion=new LinkedHashMap<>();
 @PostConstruct public void init(){buscar();}public String getBusqueda(){return busqueda;}public void setBusqueda(String v){busqueda=v;}public String getEstadio(){return estadio;}public void setEstadio(String v){estadio=v;ruta.clear();}public double getLat(){return lat;}public void setLat(double v){lat=v;ruta.clear();}public double getLon(){return lon;}public void setLon(double v){lon=v;ruta.clear();}public List<Map<String,Object>> getEstadios(){return estadios;}public BigDecimal getImporte(){return importe;}public void setImporte(BigDecimal v){importe=v;}public String getMoneda(){return moneda;}public void setMoneda(String v){moneda=v;}public Map<String,Object> getConversion(){return conversion;}
 public void buscar(){try{estadios=sesion.getApp().estadios(busqueda);if(estadios.stream().noneMatch(e->estadio.equals(Modelos.s(e,"Codigo"))))estadio=estadios.isEmpty()?"":Modelos.s(estadios.get(0),"Codigo");ruta.clear();}catch(Exception e){Avisos.error(e);}}
 public void calcular(){ruta.clear();try{ruta=sesion.getApp().ruta(estadio,lat,lon);}catch(Exception e){Avisos.error(e);}}
 public void convertir(){conversion.clear();try{conversion=sesion.getApp().convertir(importe,moneda);}catch(Exception e){Avisos.error(e);}}
 public String getMapaJson(){return Avisos.json(Map.of("estadios",estadios,"origen",List.of(lat,lon),"destino",estadio,"ruta",ruta));}
 public List<Map<String,Object>> getRutas(){return Modelos.lista(Modelos.valor(ruta,"routes"));}
}

