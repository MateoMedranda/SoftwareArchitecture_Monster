package ec.edu.monster.controladores;
import jakarta.inject.*;import jakarta.faces.view.ViewScoped;import jakarta.annotation.PostConstruct;import jakarta.faces.context.FacesContext;import java.io.Serializable;import java.util.*;import java.math.*;import ec.edu.monster.modelos.Modelos;
@Named("pagoQrBean")@ViewScoped public class PagoQrBean implements Serializable {
 @Inject private SesionBean sesion;private String contenido="",cuenta="",moneda="USD";private Map<String,Object> qr=new LinkedHashMap<>(),comprobante=new LinkedHashMap<>(),cotizacion=new LinkedHashMap<>();private List<Map<String,Object>> cuentas=new ArrayList<>();
 @PostConstruct public void init(){String t=FacesContext.getCurrentInstance().getExternalContext().getRequestParameterMap().get("token");if(t!=null){contenido=t;if(sesion.isAutenticado())validar();else sesion.retorno("pago-qr.xhtml?token="+t);}}
 public String getContenido(){return contenido;}public void setContenido(String v){contenido=v;}public String getCuenta(){return cuenta;}public void setCuenta(String v){cuenta=v;}public String getMoneda(){return moneda;}public void setMoneda(String v){moneda=v;}public Map<String,Object> getQr(){return qr;}public Map<String,Object> getComprobante(){return comprobante;}public List<Map<String,Object>> getCuentas(){return cuentas;}public Map<String,Object> getCotizacion(){return cotizacion;}public boolean isPagado(){return !Modelos.s(qr,"FacturaNumero").isBlank();}
 public void validar(){qr.clear();try{qr=sesion.getApp().resolverQr(contenido);if(isPagado())comprobante=sesion.getApp().comprobante(Modelos.s(qr,"FacturaNumero"));else{cuentas=sesion.getApp().cuentas();cuenta=cuentas.isEmpty()?"":Modelos.s(cuentas.get(0),"Numero");}cotizar();}catch(Exception e){Avisos.error(e);}}
 public void cotizar(){try{cotizacion=sesion.getApp().convertir(Modelos.n(qr,"Importe"),moneda);}catch(Exception e){cotizacion.clear();Avisos.error(e);}}
 public void confirmar(){try{var f=sesion.getApp().confirmarQr(Modelos.s(qr,"Token"),cuenta);comprobante=sesion.getApp().comprobante(Modelos.s(f,"Numero"));qr.put("FacturaNumero",Modelos.s(f,"Numero"));Avisos.ok("Pago bancario confirmado.");}catch(Exception e){Avisos.error(e);}}
}

