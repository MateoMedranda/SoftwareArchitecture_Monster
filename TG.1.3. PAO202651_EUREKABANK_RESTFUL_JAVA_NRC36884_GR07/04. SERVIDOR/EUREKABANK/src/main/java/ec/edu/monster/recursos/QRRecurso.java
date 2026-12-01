package ec.edu.monster.recursos;

import ec.edu.monster.modelos.DTO.CodigoQRDTO;
import ec.edu.monster.modelos.DTO.EstablecimientoDTO;
import ec.edu.monster.modelos.DTO.PagoDTO;
import ec.edu.monster.modelos.Respuestas.TransaccionExcepcion;
import ec.edu.monster.servicios.PagoQRService;
import ec.edu.monster.servicios.QRService;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

/**
 * API REST del modulo de pagos QR.
 */
@Stateless
@Path("qr")
@Produces(MediaType.APPLICATION_JSON)
public class QRRecurso {

    @EJB private QRService qrService;
    @EJB private PagoQRService pagoQRService;

    private String token(String authorization) {
        return Tokens.extraer(authorization);
    }

    @POST
    @Path("establecimientos")
    @Consumes(MediaType.APPLICATION_JSON)
    public EstablecimientoDTO registrarEstablecimiento(
            @HeaderParam("Authorization") String authorization,
            SolicitudRegistroEstablecimiento solicitud) throws TransaccionExcepcion {
        return qrService.registrarEstablecimiento(token(authorization), solicitud);
    }

    @GET
    @Path("establecimientos")
    public List<EstablecimientoDTO> listarEstablecimientos(
            @HeaderParam("Authorization") String authorization) throws TransaccionExcepcion {
        return qrService.listarEstablecimientos(token(authorization));
    }

    @POST
    @Path("establecimientos/{id}/codigos")
    public CodigoQRDTO generarCodigo(
            @HeaderParam("Authorization") String authorization,
            @PathParam("id") String establecimientoId,
            @QueryParam("diasVigencia") Integer diasVigencia) throws TransaccionExcepcion {
        return qrService.generarCodigo(token(authorization), establecimientoId, diasVigencia);
    }

    @GET
    @Path("establecimientos/{id}/codigos")
    public List<CodigoQRDTO> listarCodigos(
            @HeaderParam("Authorization") String authorization,
            @PathParam("id") String establecimientoId) throws TransaccionExcepcion {
        return qrService.listarCodigos(token(authorization), establecimientoId);
    }

    @GET
    @Path("imagen/{id}")
    @Produces("image/png")
    public Response imagen(@HeaderParam("Authorization") String authorization,
            @PathParam("id") String qrId) throws TransaccionExcepcion {
        byte[] imagen = qrService.generarImagen(token(authorization), qrId);
        return Response.ok(imagen, "image/png")
                .header("Cache-Control", "no-store")
                .build();
    }

    /**
     * Acepta el token puro o el contenido EUREKABANK|PAY|token.
     */
    @GET
    @Path("validar/{token}")
    public CodigoQRDTO validar(@HeaderParam("Authorization") String authorization,
            @PathParam("token") String contenido) throws TransaccionExcepcion {
        return qrService.validarQR(token(authorization), contenido);
    }

    @POST
    @Path("pagos")
    @Consumes(MediaType.APPLICATION_JSON)
    public PagoDTO pagar(@HeaderParam("Authorization") String authorization,
            SolicitudPagoQR solicitud) throws TransaccionExcepcion {
        return pagoQRService.procesarPago(token(authorization), solicitud);
    }

    @GET
    @Path("pagos")
    public List<PagoDTO> listarPagos(@HeaderParam("Authorization") String authorization,
            @QueryParam("establecimientoId") String establecimientoId) throws TransaccionExcepcion {
        return pagoQRService.listarPagos(token(authorization), establecimientoId);
    }

    @GET
    @Path("pagos/{id}")
    public PagoDTO obtenerPago(@HeaderParam("Authorization") String authorization,
            @PathParam("id") String pagoId) throws TransaccionExcepcion {
        return pagoQRService.obtenerPago(token(authorization), pagoId);
    }

    @POST
    @Path("pagos/{id}/anular")
    public PagoDTO anularPago(@HeaderParam("Authorization") String authorization,
            @PathParam("id") String pagoId) throws TransaccionExcepcion {
        return pagoQRService.anularPago(token(authorization), pagoId);
    }
}
