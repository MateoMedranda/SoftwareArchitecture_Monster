package ec.edu.monster.recursos;

import ec.edu.monster.servicios.*;
import ec.edu.monster.controladores.ControlAcceso;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

@Path("partidos")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Partidos", description = "Partidos futuros, localidades disponibles, asientos y ocupación")
public class PartidosRecurso {
    private final TicketServicio service = new TicketServicio();

    @GET
    @Operation(summary = "Listar partidos futuros", description = "Partidos cuya fecha aún no ha iniciado; se puede filtrar por equipo, estadio o ciudad.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Listado de partidos",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = java.util.Map.class)),
                            examples = @ExampleObject(value = "[{\"Codigo\":\"PAR-001\",\"EquipoLocal\":\"México\",\"EquipoVisitante\":\"Canadá\","
                                    + "\"FechaHora\":\"2026-12-25T18:00:00Z\",\"EstadioCodigo\":\"EST-012\",\"Estadio\":\"Estadio Azteca\","
                                    + "\"Ciudad\":\"Ciudad de México\",\"PaisCodigo\":\"MEX\"}]"))),
            @ApiResponse(responseCode = "500", description = "Error interno o de base de datos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response listar(
            @Parameter(description = "Texto a buscar en equipo local/visitante, estadio o ciudad", example = "Mexico") @QueryParam("q") @DefaultValue("") String q) {
        return Json.respuesta(service.partidos(q));
    }

    @GET
    @Path("{codigo}/localidades")
    @Operation(summary = "Localidades disponibles de un partido", description = "Localidades con asientos libres y su precio base.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Localidades disponibles",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = java.util.Map.class)),
                            examples = @ExampleObject(value = "[{\"Codigo\":\"PAR-001-LOC-GN\",\"Descripcion\":\"Gradería Norte\","
                                    + "\"PrecioBase\":50.00,\"Disponibilidad\":70}]"))),
            @ApiResponse(responseCode = "500", description = "Error interno o de base de datos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response localidades(
            @Parameter(description = "Código del partido", example = "PAR-001") @PathParam("codigo") String codigo) {
        return Json.respuesta(service.localidades(codigo));
    }

    @GET
    @Path("{codigo}/asientos")
    @Operation(summary = "Mapa de asientos de un partido", description = "Libera reservas vencidas y devuelve todos los asientos del partido con su estado y precio.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Asientos del partido",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = java.util.Map.class)),
                            examples = @ExampleObject(value = "[{\"Codigo\":\"PAR-001-EST-012-GN-A01\",\"Fila\":\"A\",\"Numero\":1,"
                                    + "\"Estado\":\"LIBRE\",\"LocalidadCodigo\":\"PAR-001-LOC-GN\",\"Descripcion\":\"Gradería Norte\",\"PrecioBase\":50.00}]"))),
            @ApiResponse(responseCode = "500", description = "Error interno o de base de datos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response asientos(
            @Parameter(description = "Código del partido", example = "PAR-001") @PathParam("codigo") String codigo) {
        return Json.respuesta(service.asientos(codigo));
    }

    @GET
    @Path("{codigo}/ocupacion")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Ocupación de asientos (ADMIN)", description = "Detalle de cada asiento con estado, comprador y factura. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ocupación por asiento",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = java.util.Map.class)),
                            examples = @ExampleObject(value = "[{\"Codigo\":\"PAR-001-EST-012-GN-A01\",\"Estado\":\"COMPRADO\",\"ReservadoPor\":null,"
                                    + "\"FacturaNumero\":\"TP-0123456789abcdef01234567\",\"Ocupante\":\"Ana Pérez\",\"ClienteCedula\":\"0102030405\","
                                    + "\"Nombre\":\"Ana\",\"Apellido\":\"Pérez\"}]"))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Requiere administrador", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response ocupacion(
            @Parameter(description = "Código del partido", example = "PAR-001") @PathParam("codigo") String codigo,
            @Context HttpHeaders h) {
        ControlAcceso.admin(h);
        return Json.respuesta(new AdministracionServicio().ocupacion(codigo));
    }
}
