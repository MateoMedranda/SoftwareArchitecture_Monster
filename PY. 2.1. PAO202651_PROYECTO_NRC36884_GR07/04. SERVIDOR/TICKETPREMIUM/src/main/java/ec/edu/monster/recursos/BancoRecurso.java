package ec.edu.monster.recursos;

import ec.edu.monster.modelos.DTO.Contratos.Evaluacion;
import ec.edu.monster.servicios.CreditoServicio;
import ec.edu.monster.controladores.ControlAcceso;
import ec.edu.monster.conexion.ConexionBDD;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.sql.*;

@Path("banco")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Banco (interno)", description = "Endpoints consumidos por el servicio bancario; requieren el header X-Service-Key")
public class BancoRecurso {

    @GET
    @Path("credito/evaluar/{cedula}")
    @SecurityRequirement(name = "serviceKey")
    @Operation(summary = "Evaluar crédito de un cliente (interno)", description = "Devuelve si el cliente es sujeto de crédito y su cupo máximo. Requiere X-Service-Key.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultado de la evaluación",
                    content = @Content(schema = @Schema(implementation = Evaluacion.class))),
            @ApiResponse(responseCode = "403", description = "X-Service-Key inválida", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response evaluar(
            @Parameter(description = "Cédula del cliente", example = "0102030405") @PathParam("cedula") String cedula,
            @Context HttpHeaders h) {
        ControlAcceso.interno(h);
        try (var c = ConexionBDD.abrir()) {
            return Json.respuesta(new CreditoServicio().evaluar(c, cedula));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
