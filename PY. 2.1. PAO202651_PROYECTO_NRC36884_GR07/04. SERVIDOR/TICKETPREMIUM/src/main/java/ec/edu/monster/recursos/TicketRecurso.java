package ec.edu.monster.recursos;

import ec.edu.monster.servicios.*;
import ec.edu.monster.modelos.DTO.Contratos.*;
import ec.edu.monster.modelos.DAO.BaseDAO;
import ec.edu.monster.controladores.ControlAcceso;
import ec.edu.monster.conexion.ConexionBDD;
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
import java.util.*;
import java.sql.*;

@Path("/")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Reservas y compras", description = "Salud del servicio, reserva temporal, compra de boletas, facturas, crédito y reportes de ventas")
public class TicketRecurso {
    private final TicketServicio service = new TicketServicio();

    @GET
    @Path("health")
    @Tag(name = "Salud")
    @Operation(summary = "Estado del servicio", description = "Comprueba que la aplicación y la conexión a MySQL respondan.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Servicio y base de datos operativos",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"status\":\"ok\",\"database\":\"MySQL\",\"service\":\"TicketPremium Java RESTful\"}"))),
            @ApiResponse(responseCode = "500", description = "Base de datos no disponible o error interno",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response health() {
        try (var c = ConexionBDD.abrir()) {
            BaseDAO.uno(c, "SELECT 1 ok");
            return Json.respuesta(Map.of("status", "ok", "database", "MySQL", "service", "TicketPremium Java RESTful"));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @POST
    @Path("reservas")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Reservar asientos",
            description = "Reserva temporalmente de 1 a 30 asientos por 10 minutos para el cliente autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reserva confirmada por 10 minutos",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"mensaje\":\"Reserva confirmada por 10 minutos.\"}"))),
            @ApiResponse(responseCode = "400", description = "Selección inválida", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Asiento ocupado o partido ya iniciado", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response reservar(
            @RequestBody(required = true, description = "Códigos de asiento a reservar",
                    content = @Content(schema = @Schema(implementation = Reserva.class))) String body,
            @Context HttpHeaders h) {
        service.reservar(ControlAcceso.cliente(h), Json.leer(body, Reserva.class));
        return Json.respuesta(Map.of("mensaje", "Reserva confirmada por 10 minutos."));
    }

    @DELETE
    @Path("reservas")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Liberar reservas", description = "Libera todas las reservas temporales del cliente autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reservas liberadas",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"ok\":true}"))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response liberar(@Context HttpHeaders h) {
        service.liberar(ControlAcceso.cliente(h));
        return Json.respuesta(Map.of("ok", true));
    }

    @POST
    @Path("compras")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Comprar boletas",
            description = "Registra la compra de los asientos seleccionados (EFECTIVO, CREDITO o QR). Si el método es CREDITO evalúa al cliente con el servicio bancario interno.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Factura generada",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"Numero\":\"TP-0123456789abcdef01234567\",\"Fecha\":\"2026-12-20T18:00:00Z\","
                                    + "\"Subtotal\":100.00,\"Descuento\":12.00,\"Iva\":13.20,\"Total\":101.20,"
                                    + "\"MetodoPago\":\"EFECTIVO\",\"ClienteCedula\":\"0102030405\",\"Clave\":\"compra-001\",\"CreditoCodigo\":null}"))),
            @ApiResponse(responseCode = "400", description = "Datos de compra inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Cliente no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Asiento no disponible, crédito rechazado o QR inválido", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response comprar(
            @RequestBody(required = true, description = "Solicitud de compra",
                    content = @Content(schema = @Schema(implementation = Compra.class))) String body,
            @Context HttpHeaders h) {
        return Json.respuesta(service.comprarPorFederacion(ControlAcceso.cliente(h), Json.leer(body, Compra.class)));
    }

    @GET
    @Path("facturas")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Listar mis facturas", description = "Facturas del cliente autenticado ordenadas de la más reciente a la más antigua.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Facturas del cliente",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = Map.class)),
                            examples = @ExampleObject(value = "[{\"Numero\":\"TP-0123456789abcdef01234567\",\"Fecha\":\"2026-12-20T18:00:00Z\","
                                    + "\"Subtotal\":100.00,\"Descuento\":12.00,\"Iva\":13.20,\"Total\":101.20,"
                                    + "\"MetodoPago\":\"EFECTIVO\",\"ClienteCedula\":\"0102030405\",\"Clave\":\"compra-001\",\"CreditoCodigo\":null}]"))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response facturas(@Context HttpHeaders h) {
        return Json.respuesta(service.facturas(ControlAcceso.cliente(h)));
    }

    @GET
    @Path("facturas/{numero}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Consultar una factura", description = "Devuelve la factura, sus detalles (asientos, partido y ocupante) y la tabla de amortización si fue a crédito.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Factura con detalles",
                    content = @Content(schema = @Schema(implementation = Map.class),
                            examples = @ExampleObject(value = "{\"Factura\":{\"Numero\":\"TP-0123456789abcdef01234567\",\"Total\":101.20,\"MetodoPago\":\"EFECTIVO\"},"
                                    + "\"Detalles\":[{\"FacturaNumero\":\"TP-0123456789abcdef01234567\",\"AsientoCodigo\":\"PAR-001-EST-012-GN-A01\","
                                    + "\"PrecioUnitario\":100.00,\"Ocupante\":\"Ana Pérez\",\"PartidoCodigo\":\"PAR-001\",\"Fila\":\"A\",\"Numero\":1,"
                                    + "\"EquipoLocal\":\"México\",\"EquipoVisitante\":\"Canadá\"}],\"Amortizacion\":[]}"))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Factura no encontrada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response factura(
            @Parameter(description = "Número de factura", example = "TP-0123456789abcdef01234567") @PathParam("numero") String n,
            @Context HttpHeaders h) {
        return Json.respuesta(service.factura(ControlAcceso.cliente(h), n));
    }

    @GET
    @Path("credito/evaluar")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Evaluar crédito del cliente", description = "Evalúa la capacidad de crédito del cliente autenticado usando el servicio bancario interno.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Resultado de la evaluación",
                    content = @Content(schema = @Schema(implementation = Evaluacion.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response credito(@Context HttpHeaders h) {
        String cedula = ControlAcceso.cliente(h);
        try (var c = ConexionBDD.abrir()) {
            return Json.respuesta(new CreditoServicio().evaluar(c, cedula));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @GET
    @Path("reportes/ventas/{codigo}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Reporte de ventas por partido (ADMIN)", description = "Totales vendidos y recaudados por localidad para un partido. Requiere rol ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Reporte por localidad",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = Map.class)),
                            examples = @ExampleObject(value = "[{\"Localidad\":\"Gradería\",\"Vendidos\":10,\"TotalRecaudado\":500.00,\"NetoSinIva\":440.00}]"))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Requiere administrador", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response ventas(
            @Parameter(description = "Código del partido", example = "PAR-001") @PathParam("codigo") String codigo,
            @Context HttpHeaders h) {
        ControlAcceso.admin(h);
        return Json.respuesta(new AdministracionServicio().ventas(codigo));
    }
}
