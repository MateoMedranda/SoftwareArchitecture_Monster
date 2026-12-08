package ec.edu.monster.servicios;
import org.json.*;
/** Cliente de operaciones SOAP, con DTOs XML definidos en el WSDL. */
public final class ClienteMashup {
 public Object consultar(String op,String token,JSONObject p)throws Exception{
  String result;
  switch(op){case "convertir":result="conversion";break;case "listarAgencias":result="agencia";break;case "listarEstablecimientos":case "registrarEstablecimiento":result="establecimiento";break;case "validarQR":case "generarQR":case "listarCodigosQR":result="codigoQR";break;default:result="pago";}
  boolean list=op.startsWith("listar")||"historialPagosQR".equals(op);
  String body=SoapTransport.params(p);if("registrarEstablecimiento".equals(op))body="<solicitud>"+body+"</solicitud>";
  return SoapTransport.request("MashupServicio/MashupControlador",op,token,body,result,list);
 }
}
