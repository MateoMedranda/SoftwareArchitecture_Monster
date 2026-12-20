package ec.edu.monster.controladores;
import jakarta.inject.*;import jakarta.faces.view.ViewScoped;import jakarta.annotation.PostConstruct;import java.io.Serializable;import java.util.*;import ec.edu.monster.modelos.Modelos;
@Named("facturasBean")@ViewScoped public class FacturasBean implements Serializable {
 @Inject private SesionBean sesion;private List<Map<String,Object>> facturas=new ArrayList<>();private Map<String,Object> seleccionada,comprobante;
 @PostConstruct public void init(){if(sesion.isAutenticado())try{facturas=sesion.getApp().facturas();}catch(Exception e){Avisos.error(e);}}
 public List<Map<String,Object>> getFacturas(){return facturas;}public Map<String,Object> getSeleccionada(){return seleccionada;}public Map<String,Object> getComprobante(){return comprobante;}public List<Map<String,Object>> getDetalles(){return seleccionada==null?List.of():Modelos.lista(Modelos.valor(seleccionada,"Detalles"));}public List<Map<String,Object>> getCuotas(){return seleccionada==null?List.of():Modelos.lista(Modelos.valor(seleccionada,"Amortizacion"));}
 public void ver(String n){try{seleccionada=sesion.getApp().factura(n);}catch(Exception e){Avisos.error(e);}}public void comprobar(String n){try{comprobante=sesion.getApp().comprobante(n);}catch(Exception e){Avisos.error(e);}}
}

