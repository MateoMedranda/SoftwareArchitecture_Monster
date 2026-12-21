package ec.edu.monster.recursos;

import ec.edu.monster.servicios.AdministracionServicio;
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
import java.util.Map;

@Path("admin")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Administración", description = "CRUD de catálogos permitidos: Partidos, Estadios, Localidades, Clientes y Paises (requiere rol ADMIN)")
public class AdministracionRecurso {
    private final AdministracionServicio service = new AdministracionServicio();

    private String tabla(String raw) {
        return AdministracionServicio.CAMPOS.keySet().stream().filter(t -> t.equalsIgnoreCase(raw)).findFirst()
                .orElseThrow(() -> new Json.Problema(400, "Catálogo no permitido."));
    }

    @GET
    @Path("{tabla}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar catálogo (ADMIN)", description = "Devuelve todos los registros de la tabla indicada ordenados por su identificador. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registros del catálogo",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = Map.class)),
                            examples = @ExampleObject(value = "[{\"Codigo\":\"PAR-001\",\"EquipoLocal\":\"México\",\"EquipoVisitante\":\"Canadá\","
                                    + "\"FechaHora\":\"2026-12-25 18:00:00\",\"EstadioCodigo\":\"EST-012\"}]"))),
            @ApiResponse(responseCode = "400", description = "Catálogo no permitido", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Requiere administrador", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response listar(
            @Parameter(description = "Catálogo a consultar", schema = @Schema(type = "string", allowableValues = {"Partidos", "Estadios", "Localidades", "Clientes", "Paises"}, defaultValue = "Partidos")) @PathParam("tabla") String tabla,
            @Context HttpHeaders h) {
        ControlAcceso.admin(h);
        return Json.respuesta(service.listar(tabla(tabla)));
    }

    @POST
    @Path("{tabla}")
    @Consumes(MediaType.APPLICATION_JSON)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Crear registro (ADMIN)", description = "Inserta un registro en el catálogo. Campos: Partidos(Codigo,EquipoLocal,EquipoVisitante,FechaHora,EstadioCodigo); Estadios(Codigo,Nombre,Ciudad,CapacidadTotal,PaisCodigo,Latitud,Longitud); Localidades(Codigo,Descripcion,Capacidad,PrecioBase,EstadioCodigo); Clientes(Cedula,Usuario,Nombre,Apellido,FechaNacimiento,Genero,Telefono,Email); Paises(Codigo,Nombre,Continente). Los clientes creados usan la contraseña por defecto MONSTER9. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro guardado",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"mensaje\":\"Registro guardado.\"}"))),
            @ApiResponse(responseCode = "400", description = "Campo no permitido, dato inválido o catálogo no permitido", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Requiere administrador", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response crear(
            @Parameter(description = "Catálogo destino", schema = @Schema(type = "string", allowableValues = {"Partidos", "Estadios", "Localidades", "Clientes", "Paises"})) @PathParam("tabla") String tabla,
            @RequestBody(required = true, description = "Campos del registro según el catálogo",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"Codigo\":\"PAR-002\",\"EquipoLocal\":\"Argentina\",\"EquipoVisitante\":\"Brasil\","
                                    + "\"FechaHora\":\"2026-12-28T20:00:00Z\",\"EstadioCodigo\":\"EST-012\"}"))) String body,
            @Context HttpHeaders h) {
        ControlAcceso.admin(h);
        return Json.respuesta(service.guardar(tabla(tabla), null, Json.mapa(body)));
    }

    @PUT
    @Path("{tabla}/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Editar registro (ADMIN)", description = "Actualiza los campos enviados del registro identificado por id. No se puede cambiar el estadio de un partido con ventas, reservas o pagos QR pendientes. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro actualizado",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"mensaje\":\"Registro guardado.\"}"))),
            @ApiResponse(responseCode = "400", description = "Campo no permitido o datos inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Requiere administrador", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Conflicto con ventas, reservas o pagos pendientes", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response editar(
            @Parameter(description = "Catálogo destino", schema = @Schema(type = "string", allowableValues = {"Partidos", "Estadios", "Localidades", "Clientes", "Paises"})) @PathParam("tabla") String tabla,
            @Parameter(description = "Identificador del registro", example = "PAR-001") @PathParam("id") String id,
            @RequestBody(required = true, description = "Campos a modificar",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"EquipoLocal\":\"México\",\"FechaHora\":\"2026-12-26T18:00:00Z\"}"))) String body,
            @Context HttpHeaders h) {
        ControlAcceso.admin(h);
        return Json.respuesta(service.guardar(tabla(tabla), id, Json.mapa(body)));
    }

    @DELETE
    @Path("{tabla}/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Eliminar registro (ADMIN)", description = "Elimina el registro indicado. No permite eliminarse a sí mismo ni borrar clientes con historial de ventas ni partidos con ventas/reservas/pagos pendientes. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Registro eliminado",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"mensaje\":\"Registro eliminado.\"}"))),
            @ApiResponse(responseCode = "400", description = "No puede eliminar su propio usuario o catálogo no permitido", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Requiere administrador", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Registro no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "El cliente tiene historial de ventas o el partido tiene ventas/reservas/pagos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response borrar(
            @Parameter(description = "Catálogo destino", schema = @Schema(type = "string", allowableValues = {"Partidos", "Estadios", "Localidades", "Clientes", "Paises"})) @PathParam("tabla") String tabla,
            @Parameter(description = "Identificador del registro", example = "PAR-001") @PathParam("id") String id,
            @Context HttpHeaders h) {
        service.eliminar(tabla(tabla), id, ControlAcceso.admin(h));
        return Json.respuesta(Map.of("mensaje", "Registro eliminado."));
    }
}
