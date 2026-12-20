package ec.edu.monster.controladores;
import jakarta.inject.*;import jakarta.enterprise.context.SessionScoped;import java.io.Serializable;import java.util.*;import java.math.*;import ec.edu.monster.modelos.Modelos;
@Named("carritoBean")@SessionScoped public class CarritoBean implements Serializable {
 @Inject private SesionBean sesion;private String metodo="EFECTIVO",moneda="USD";private int plazo=6;private Map<String,Object> confirmada=new LinkedHashMap<>(),cotizacion=new LinkedHashMap<>();
 public String getMetodo(){return metodo;}public void setMetodo(String v){if(!Objects.equals(v,metodo))sesion.getApp().cambiar();metodo=v;}public int getPlazo(){return plazo;}public void setPlazo(int v){if(v!=plazo)sesion.getApp().cambiar();plazo=v;}public String getMoneda(){return moneda;}public void setMoneda(String v){moneda=v;}public List<String> getMonedas(){return List.of("USD","EUR","MXN","CAD","GBP","BRL","JPY");}
 public List<Map<String,Object>> getCarrito(){return sesion.getApp().getCarrito();}public Map<String,BigDecimal> getTotales(){return sesion.getApp().totales(metodo);}public Map<String,Object> getQr(){return sesion.getApp().getQr();}public Map<String,Object> getConfirmada(){return confirmada;}public Map<String,Object> getCotizacion(){return cotizacion;}
 public void modificar(){sesion.getApp().cambiar();cotizar();}public void cotizar(){try{BigDecimal total=getQr().isEmpty()?getTotales().get("Total"):Modelos.n(getQr(),"Total");cotizacion=sesion.getApp().convertir(total,moneda);}catch(Exception e){cotizacion=new LinkedHashMap<>();Avisos.error(e);}}
 public void reservar(){try{sesion.getApp().reservar();Avisos.ok("Reserva confirmada por 10 minutos.");}catch(Exception e){Avisos.error(e);}}
 public void quitar(Map<String,Object> i){try{sesion.getApp().quitar(i);cotizar();}catch(Exception e){Avisos.error(e);}}
 public void vaciar(){try{sesion.getApp().vaciar();cotizacion.clear();}catch(Exception e){Avisos.error(e);}}
 public void comprar(){try{confirmada=sesion.getApp().comprar(metodo,plazo);Avisos.ok("Compra confirmada. Factura "+Modelos.s(confirmada,"Numero"));}catch(Exception e){Avisos.error(e);}}
 public void generarQr(){try{metodo="QR";sesion.getApp().generarQr();cotizar();}catch(Exception e){Avisos.error(e);}}
 public void consultarPago(){try{var state=sesion.getApp().estadoQr();String numero=Modelos.s(state,"FacturaNumero");if(!numero.isBlank()){confirmada=Modelos.mapa(Modelos.valor(sesion.getApp().factura(numero),"Factura"));Avisos.ok("Pago bancario confirmado. Factura "+numero);}}catch(Exception e){Avisos.error(e);}}
 public void credito(){try{var c=sesion.getApp().credito();Avisos.ok(Modelos.s(c,"motivo")+" Cupo USD "+Modelos.s(c,"maximo"));}catch(Exception e){Avisos.error(e);}}
}

