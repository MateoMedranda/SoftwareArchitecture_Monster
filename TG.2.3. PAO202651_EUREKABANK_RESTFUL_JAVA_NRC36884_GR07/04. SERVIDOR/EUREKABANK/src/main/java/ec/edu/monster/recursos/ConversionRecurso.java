package ec.edu.monster.recursos;

import ec.edu.monster.modelos.DTO.ConversionDTO;
import ec.edu.monster.modelos.Respuestas.TransaccionExcepcion;
import ec.edu.monster.servicios.ConversionServicio;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Stateless
@Path("conversion")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ConversionRecurso {

    @EJB private ConversionServicio conversionServicio;

    @POST
    public ConversionDTO convertir(@HeaderParam("Authorization") String authorization,
            SolicitudConversion solicitud) throws TransaccionExcepcion {
        if (solicitud == null) {
            throw new TransaccionExcepcion("Solicitud requerida",
                    new ec.edu.monster.modelos.Respuestas.RespuestaError(
                            "CAMPO_REQUERIDO", "El cuerpo JSON es obligatorio.", "body"));
        }
        return conversionServicio.convertir(Tokens.extraer(authorization),
                solicitud.getImporte(), solicitud.getOrigen(), solicitud.getDestino());
    }
}
