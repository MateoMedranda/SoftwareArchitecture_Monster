package ec.edu.monster.controladores;
import ec.edu.monster.modelos.DTO.*;
import ec.edu.monster.modelos.Respuestas.TransaccionExcepcion;
import ec.edu.monster.recursos.*;
import ec.edu.monster.servicios.*;
import jakarta.ejb.*;
import jakarta.jws.*;
import java.math.BigDecimal;
import java.util.List;
/** Operaciones del taller ampliado. El JWT viaja en la cabecera SOAP token. */
@Stateless
@WebService(serviceName="MashupServicio",portName="MashupServicioPort",targetNamespace="http://servicios.monster.edu.ec/")
public class MashupControlador {
 @EJB private ConversionServicio conversion;
 @EJB private AgenciaServicio agencias;
 @EJB private QRService qr;
 @EJB private PagoQRService pagos;
 @WebMethod @WebResult(name="conversion")
 public ConversionDTO convertir(@WebParam(name="token",header=true) String token,@WebParam(name="importe") BigDecimal importe,@WebParam(name="origen") String origen,@WebParam(name="destino") String destino) throws TransaccionExcepcion {return conversion.convertir(token,importe,origen,destino);}
 @WebMethod @WebResult(name="agencia")
 public List<AgenciaDTO> listarAgencias(){return agencias.listarActivas();}
 @WebMethod @WebResult(name="codigoQR")
 public CodigoQRDTO validarQR(@WebParam(name="token",header=true) String token,@WebParam(name="contenido") String contenido) throws TransaccionExcepcion {return qr.validarQR(token,contenido);}
 @WebMethod @WebResult(name="pago")
 public PagoDTO pagarQR(@WebParam(name="token",header=true) String token,@WebParam(name="contenido") String contenido,@WebParam(name="cuentaOrigenId") String cuentaOrigenId,@WebParam(name="importe") BigDecimal importe,@WebParam(name="claveIdempotencia") String claveIdempotencia) throws TransaccionExcepcion {
  SolicitudPagoQR solicitud=new SolicitudPagoQR();solicitud.setToken(contenido);solicitud.setCuentaOrigenId(cuentaOrigenId);solicitud.setImporte(importe);solicitud.setClaveIdempotencia(claveIdempotencia);return pagos.procesarPago(token,solicitud);
 }
 @WebMethod @WebResult(name="pago")
 public List<PagoDTO> historialPagosQR(@WebParam(name="token",header=true) String token,@WebParam(name="establecimientoId") String establecimientoId) throws TransaccionExcepcion {return pagos.listarPagos(token,establecimientoId);}
 @WebMethod @WebResult(name="pago")
 public PagoDTO comprobantePagoQR(@WebParam(name="token",header=true) String token,@WebParam(name="pagoId") String pagoId) throws TransaccionExcepcion {return pagos.obtenerPago(token,pagoId);}
 @WebMethod @WebResult(name="pago")
 public PagoDTO anularPagoQR(@WebParam(name="token",header=true) String token,@WebParam(name="pagoId") String pagoId) throws TransaccionExcepcion {return pagos.anularPago(token,pagoId);}
 @WebMethod @WebResult(name="establecimiento")
 public List<EstablecimientoDTO> listarEstablecimientos(@WebParam(name="token",header=true) String token) throws TransaccionExcepcion {return qr.listarEstablecimientos(token);}
 @WebMethod @WebResult(name="establecimiento")
 public EstablecimientoDTO registrarEstablecimiento(@WebParam(name="token",header=true) String token,@WebParam(name="solicitud") SolicitudRegistroEstablecimiento solicitud) throws TransaccionExcepcion {return qr.registrarEstablecimiento(token,solicitud);}
 @WebMethod @WebResult(name="codigoQR")
 public CodigoQRDTO generarQR(@WebParam(name="token",header=true) String token,@WebParam(name="establecimientoId") String establecimientoId,@WebParam(name="diasVigencia") Integer diasVigencia) throws TransaccionExcepcion {return qr.generarCodigo(token,establecimientoId,diasVigencia);}
 @WebMethod @WebResult(name="codigoQR")
 public List<CodigoQRDTO> listarCodigosQR(@WebParam(name="token",header=true) String token,@WebParam(name="establecimientoId") String establecimientoId) throws TransaccionExcepcion {return qr.listarCodigos(token,establecimientoId);}
 @WebMethod @WebResult(name="imagen")
 public byte[] imagenQR(@WebParam(name="token",header=true) String token,@WebParam(name="qrId") String qrId) throws TransaccionExcepcion {return qr.generarImagen(token,qrId);}
}
