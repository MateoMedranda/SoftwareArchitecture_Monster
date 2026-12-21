package ec.edu.monster.recursos;

import ec.edu.monster.servicios.TicketServicio;
import ec.edu.monster.modelos.DTO.Contratos.Venta;
import ec.edu.monster.controladores.ControlAcceso;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

@Path("fifa")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "FIFA (interno)", description = "Confirmación de ventas y partidos para la Federación")
public class FifaRecurso {

    @POST
    @Path("confirmar-venta")
    @Consumes(MediaType.APPLICATION_JSON)
    @SecurityRequirement(name = "serviceKey")
    @Operation(summary = "Confirmar venta (interno)", description = "Registra la compra y genera la factura en nombre del cliente indicado. Requiere X-Service-Key.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Factura generada",
                    content = @Content(schema = @Schema(implementation = java.util.Map.class),
                            examples = @ExampleObject(value = "{\"Numero\":\"TP-0123456789abcdef01234567\",\"Total\":101.20,"
                                    + "\"MetodoPago\":\"EFECTIVO\",\"ClienteCedula\":\"0102030405\"}"))),
            @ApiResponse(responseCode = "400", description = "Solicitud inválida", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "X-Service-Key inválida", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Asiento no disponible o pago rechazado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response vender(
            @RequestBody(required = true, description = "Cédula del cliente y compra a confirmar",
                    content = @Content(schema = @Schema(implementation = Venta.class),
                            examples = @ExampleObject(value = "{\"cedula\":\"0102030405\",\"compra\":{\"clave\":\"compra-001\",\"metodo\":\"EFECTIVO\","
                                    + "\"plazo\":6,\"asientos\":[{\"asiento\":\"PAR-001-EST-012-GN-A01\",\"ocupante\":\"Ana Pérez\"}]}}"))) String body,
            @Context HttpHeaders h) {
        ControlAcceso.interno(h);
        var req = Json.leer(body, Venta.class);
        return Json.respuesta(new TicketServicio().comprar(req.Cedula(), req.Compra()));
    }

    @GET
    @Path("partidos")
    @Operation(summary = "Listar partidos futuros (FIFA)", description = "Partidos futuros con filtro opcional por equipo, estadio o ciudad.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de partidos",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = java.util.Map.class)),
                            examples = @ExampleObject(value = "[{\"Codigo\":\"PAR-001\",\"EquipoLocal\":\"México\",\"EquipoVisitante\":\"Canadá\","
                                    + "\"FechaHora\":\"2026-12-25T18:00:00Z\",\"EstadioCodigo\":\"EST-012\",\"Estadio\":\"Estadio Azteca\","
                                    + "\"Ciudad\":\"Ciudad de México\",\"PaisCodigo\":\"MEX\"}]"))),
            @ApiResponse(responseCode = "500", description = "Error interno o de base de datos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response partidos(
            @Parameter(description = "Texto a buscar en equipo local/visitante, estadio o ciudad", example = "Mexico") @QueryParam("q") @DefaultValue("") String q) {
        return Json.respuesta(new TicketServicio().partidos(q));
    }
}
