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
import java.sql.*;

@Path("pagos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Pagos QR", description = "Generación, consulta, resolución y confirmación de pagos con QR, cuentas bancarias y comprobantes")
public class PagosRecurso {
    private final TicketServicio service = new TicketServicio();

    @POST
    @Path("qr")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Generar QR de pago", description = "Reserva los asientos por 5 minutos y genera un QR con el importe total para el método de pago QR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "QR generado",
                    content = @Content(schema = @Schema(implementation = java.util.Map.class),
                            examples = @ExampleObject(value = "{\"Token\":\"AB12...64_HEX\",\"Total\":101.20,\"Expira\":\"2026-12-20T18:05:00\","
                                    + "\"Url\":\"http://localhost:9083/TICKETPREMIUM_CLIWEB_RESTFUL/pago-qr.xhtml?token=AB12...\","
                                    + "\"Imagen\":\"data:image/png;base64,iVBORw0KGgo...\",\"Simulado\":false}"))),
            @ApiResponse(responseCode = "400", description = "Método distinto de QR o selección inválida", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "Asiento no disponible", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response qr(
            @RequestBody(required = true, description = "Compra con metodo QR",
                    content = @Content(schema = @Schema(implementation = Compra.class),
                            examples = @ExampleObject(value = "{\"clave\":\"compra-qr-001\",\"metodo\":\"QR\",\"plazo\":6,"
                                    + "\"asientos\":[{\"asiento\":\"PAR-001-EST-012-GN-A01\",\"ocupante\":\"Ana Pérez\"}]}"))) String body,
            @Context HttpHeaders h) {
        return Json.respuesta(service.generarQr(ControlAcceso.cliente(h), Json.leer(body, Compra.class)));
    }

    @GET
    @Path("qr/{token}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Consultar QR por token", description = "Devuelve los datos del pago QR del cliente autenticado; falla si el QR venció.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Datos del QR",
                    content = @Content(schema = @Schema(implementation = java.util.Map.class),
                            examples = @ExampleObject(value = "{\"Token\":\"AB12...64_HEX\",\"ClienteCedula\":\"0102030405\",\"Importe\":101.20,"
                                    + "\"Expira\":\"2026-12-20T18:05:00\",\"CompraJson\":\"{...}\",\"FacturaNumero\":null,\"CuentaDestino\":\"TP-RECAUDACION\"}"))),
            @ApiResponse(responseCode = "400", description = "Token o URL de QR inválido", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "QR no encontrado para el usuario", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "410", description = "QR vencido", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response consultar(
            @Parameter(description = "Token de 64 caracteres hexadecimales o URL completa del QR", example = "AB12...64_HEX") @PathParam("token") String token,
            @Context HttpHeaders h) {
        return Json.respuesta(service.consultarQr(ControlAcceso.cliente(h), token));
    }

    @POST
    @Path("qr/resolver")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Resolver contenido escaneado del QR", description = "Acepta el token o la URL leída del QR y devuelve los datos del pago.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Datos del QR",
                    content = @Content(schema = @Schema(implementation = java.util.Map.class),
                            examples = @ExampleObject(value = "{\"Token\":\"AB12...64_HEX\",\"ClienteCedula\":\"0102030405\",\"Importe\":101.20,"
                                    + "\"Expira\":\"2026-12-20T18:05:00\",\"CompraJson\":\"{...}\",\"FacturaNumero\":null,\"CuentaDestino\":\"TP-RECAUDACION\"}"))),
            @ApiResponse(responseCode = "400", description = "Contenido del QR inválido", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "QR no encontrado para el usuario", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "410", description = "QR vencido", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response resolver(
            @RequestBody(required = true, description = "Contenido escaneado del QR",
                    content = @Content(schema = @Schema(implementation = Contenido.class),
                            examples = @ExampleObject(value = "{\"contenido\":\"AB12...64_HEX\"}"))) String body,
            @Context HttpHeaders h) {
        return Json.respuesta(service.consultarQr(ControlAcceso.cliente(h), Json.leer(body, Contenido.class).Contenido()));
    }

    @POST
    @Path("qr/confirmar")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Confirmar débito QR", description = "Debita el importe de la cuenta de origen del cliente y registra la compra con la factura correspondiente.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Factura generada",
                    content = @Content(schema = @Schema(implementation = java.util.Map.class),
                            examples = @ExampleObject(value = "{\"Numero\":\"TP-0123456789abcdef01234567\",\"Fecha\":\"2026-12-20T18:02:00Z\","
                                    + "\"Subtotal\":100.00,\"Descuento\":0.00,\"Iva\":15.00,\"Total\":115.00,"
                                    + "\"MetodoPago\":\"QR\",\"ClienteCedula\":\"0102030405\",\"Clave\":\"compra-qr-001\",\"CreditoCodigo\":null}"))),
            @ApiResponse(responseCode = "400", description = "Cuenta de origen inválida o contenido inválido", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "La cuenta no pertenece al cliente o está inactiva", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "QR no encontrado", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "409", description = "QR vencido/usado, importe distinto o saldo insuficiente", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "410", description = "QR vencido", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response confirmar(
            @RequestBody(required = true, description = "Contenido del QR y cuenta bancaria de origen",
                    content = @Content(schema = @Schema(implementation = Confirmacion.class),
                            examples = @ExampleObject(value = "{\"contenido\":\"AB12...64_HEX\",\"cuentaOrigen\":\"DEMO-001\"}"))) String body,
            @Context HttpHeaders h) {
        String cedula = ControlAcceso.cliente(h);
        return Json.respuesta(service.comprarPorFederacion(cedula, service.solicitudQr(cedula, Json.leer(body, Confirmacion.class))));
    }

    @GET
    @Path("cuentas")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Cuentas bancarias del cliente", description = "Cuentas activas del cliente autenticado que pueden usarse como origen de un pago QR.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Cuentas del cliente",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = java.util.Map.class)),
                            examples = @ExampleObject(value = "[{\"Numero\":\"DEMO-001\",\"Tipo\":\"AHORROS\",\"Saldo\":1500.00}]"))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response cuentas(@Context HttpHeaders h) {
        String cedula = ControlAcceso.cliente(h);
        try (var c = ConexionBDD.abrir()) {
            return Json.respuesta(new PagoServicio().cuentas(c, cedula));
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    @GET
    @Path("comprobantes/{numero}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Comprobante de pago QR", description = "Devuelve el comprobante bancario asociado a una factura pagada con QR del cliente autenticado.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Comprobante del pago",
                    content = @Content(schema = @Schema(implementation = java.util.Map.class),
                            examples = @ExampleObject(value = "{\"Referencia\":\"QR-0123456789abcdef0123456789abcdef\",\"FacturaNumero\":\"TP-0123456789abcdef01234567\","
                                    + "\"CuentaOrigen\":\"DEMO-001\",\"CuentaDestino\":\"TP-RECAUDACION\",\"Importe\":115.00,"
                                    + "\"Fecha\":\"2026-12-20T18:02:00Z\",\"SaldoPosterior\":1385.00}"))),
            @ApiResponse(responseCode = "401", description = "Sesión no iniciada o expirada", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Factura no encontrada o sin pago QR", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response comprobante(
            @Parameter(description = "Número de factura", example = "TP-0123456789abcdef01234567") @PathParam("numero") String numero,
            @Context HttpHeaders h) {
        String cedula = ControlAcceso.cliente(h);
        try (var c = ConexionBDD.abrir()) {
            if (BaseDAO.uno(c, "SELECT Numero FROM Facturas WHERE Numero=? AND ClienteCedula=?", numero, cedula) == null) {
                throw new Json.Problema(404, "Factura no encontrada.");
            }
            var pago = new PagoServicio().comprobante(c, numero);
            if (pago == null) {
                throw new Json.Problema(404, "La factura no tiene pago bancario QR.");
            }
            return Json.respuesta(pago);
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }
}
