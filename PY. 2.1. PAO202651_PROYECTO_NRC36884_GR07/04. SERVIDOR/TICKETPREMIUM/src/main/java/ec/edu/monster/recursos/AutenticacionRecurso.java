package ec.edu.monster.recursos;

import ec.edu.monster.modelos.DTO.Contratos.*;
import ec.edu.monster.servicios.SeguridadServicio;
import io.swagger.v3.oas.annotations.Operation;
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

@Path("auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Autenticación", description = "Registro de clientes e inicio/cierre de sesión con token Bearer")
public class AutenticacionRecurso {
    private final SeguridadServicio service = new SeguridadServicio();

    @POST
    @Path("login")
    @Operation(summary = "Iniciar sesión", description = "Valida usuario y contraseña y devuelve un token válido por 8 horas.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión iniciada",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"Token\":\"A1B2C3...64_HEX\",\"Cedula\":\"0102030405\","
                                    + "\"Usuario\":\"CLIENTE1\",\"Nombre\":\"Ana Pérez\",\"Rol\":\"CLIENTE\"}"))),
            @ApiResponse(responseCode = "400", description = "Faltan usuario o contraseña", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Credenciales incorrectas", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response login(
            @RequestBody(required = true, description = "Credenciales del usuario",
                    content = @Content(schema = @Schema(implementation = Login.class),
                            examples = @ExampleObject(value = "{\"usuario\":\"CLIENTE1\",\"password\":\"MONSTER9\"}"))) String body) {
        return Json.respuesta(service.login(Json.leer(body, Login.class)));
    }

    @POST
    @Path("registro")
    @Operation(summary = "Registrar cliente", description = "Crea un cliente con rol CLIENTE y genera su nombre de usuario.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cuenta creada",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"usuario\":\"CLIENTE2\",\"mensaje\":\"Cuenta creada. Su usuario es CLIENTE2\"}"))),
            @ApiResponse(responseCode = "400", description = "Datos inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno o de base de datos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response registrar(
            @RequestBody(required = true, description = "Datos del nuevo cliente",
                    content = @Content(schema = @Schema(implementation = Registro.class),
                            examples = @ExampleObject(value = "{\"Cedula\":\"0102030405\",\"Nombre\":\"Ana\",\"Apellido\":\"Pérez\","
                                    + "\"FechaNacimiento\":\"1995-05-20\",\"Genero\":\"FEMENINO\",\"Email\":\"ana@example.com\","
                                    + "\"Password\":\"ClaveSegura1\"}"))) String body) {
        return Json.respuesta(service.registrar(Json.leer(body, Registro.class)));
    }

    @POST
    @Path("logout")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cerrar sesión", description = "Invalida el token Bearer del usuario autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Sesión cerrada",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"ok\":true}"))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response salir(@Context HttpHeaders h) {
        service.salir(h.getHeaderString("Authorization"));
        return Json.respuesta(Map.of("ok", true));
    }
}
