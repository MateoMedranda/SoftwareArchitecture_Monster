package ec.edu.monster.recursos;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.tags.Tag;

@OpenAPIDefinition(
        info = @Info(
                title = "TicketPremium RESTful API",
                version = "1.0.0",
                description = "Servicios REST para la venta de boletas de la Copa Mundial FIFA, "
                        + "pagos con QR, evaluación de crédito, mashups de estadios/monedas/rutas y administración."),
        servers = @Server(url = "/TICKETPREMIUM_RESTFUL", description = "Aplicación TICKETPREMIUM_RESTFUL"),
        tags = {
                @Tag(name = "Salud", description = "Estado del servicio y de la base de datos"),
                @Tag(name = "Autenticación", description = "Registro, inicio y cierre de sesión"),
                @Tag(name = "Partidos", description = "Catálogo de partidos, localidades, asientos y ocupación"),
                @Tag(name = "Reservas y compras", description = "Reserva temporal, compra de boletas, facturas y crédito"),
                @Tag(name = "Pagos QR", description = "Generación, consulta y confirmación de pagos con QR"),
                @Tag(name = "Mashup", description = "Estadios, conversión de monedas y rutas"),
                @Tag(name = "Administración", description = "CRUD de catálogos (requiere rol ADMIN)"),
                @Tag(name = "Banco (interno)", description = "Servicio consumido por el banco con X-Service-Key"),
                @Tag(name = "FIFA (interno)", description = "Servicio consumido por FIFA con X-Service-Key")
        })
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "Token devuelto por POST /auth/login",
        description = "Enviar el campo Token de la respuesta de login como `Authorization: Bearer <Token>`.")
@SecurityScheme(
        name = "serviceKey",
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER,
        paramName = "X-Service-Key",
        description = "Clave compartida para los servicios internos (SERVICE_KEY).")
public final class OpenApiInfo {
    private OpenApiInfo() {
    }
}
