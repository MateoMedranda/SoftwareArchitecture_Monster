package ec.edu.monster.recursos;

import ec.edu.monster.servicios.MashupServicio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import java.math.BigDecimal;

@Path("mashups")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Mashup", description = "Estadios, conversión de monedas y rutas de conducción")
public class MashupRecurso {
    private final MashupServicio service = new MashupServicio();

    @GET
    @Path("estadios")
    @Operation(summary = "Buscar estadios", description = "Filtra estadios por nombre, ciudad o país.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Estadios encontrados",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = java.util.Map.class)),
                            examples = @ExampleObject(value = "[{\"Codigo\":\"EST-012\",\"Nombre\":\"Estadio Azteca\",\"Ciudad\":\"Ciudad de México\","
                                    + "\"CapacidadTotal\":87000,\"PaisCodigo\":\"MEX\",\"Latitud\":-19.3029000,\"Longitud\":-99.1505000}]"))),
            @ApiResponse(responseCode = "500", description = "Error interno o de base de datos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response estadios(
            @Parameter(description = "Texto a buscar en nombre, ciudad o país", example = "Mexico") @QueryParam("q") @DefaultValue("") String q) {
        return Json.respuesta(service.estadios(q));
    }

    @GET
    @Path("monedas")
    @Operation(summary = "Convertir monedas", description = "Convierte un importe entre dos monedas ISO 4217 usando las tasas del proveedor externo.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Conversión realizada",
                    content = @Content(schema = @Schema(implementation = java.util.Map.class),
                            examples = @ExampleObject(value = "{\"importe\":100,\"origen\":\"USD\",\"destino\":\"EUR\","
                                    + "\"tasa\":0.92,\"convertido\":92.00,\"fecha\":\"2026-12-20\"}"))),
            @ApiResponse(responseCode = "400", description = "Importe o moneda inválidos", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "Moneda no disponible en el proveedor", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "502", description = "Cotización inválida del proveedor", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response monedas(
            @Parameter(description = "Importe a convertir", example = "100") @QueryParam("importe") BigDecimal importe,
            @Parameter(description = "Moneda de origen (ISO 4217)", example = "USD") @QueryParam("origen") @DefaultValue("USD") String origen,
            @Parameter(description = "Moneda de destino (ISO 4217)", example = "EUR") @QueryParam("destino") @DefaultValue("EUR") String destino) {
        return Json.respuesta(service.convertir(importe, origen, destino));
    }

    @GET
    @Path("rutas")
    @Operation(summary = "Ruta de conducción a un estadio", description = "Calcula la ruta en automóvil desde las coordenadas indicadas hasta el estadio usando OSRM (respuesta GeoJSON).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Ruta calculada (GeoJSON OSRM)",
                    content = @Content(schema = @Schema(implementation = java.util.Map.class),
                            examples = @ExampleObject(value = "{\"code\":\"Ok\",\"routes\":[{\"distance\":12000.5,\"duration\":1500.2,"
                                    + "\"geometry\":{\"type\":\"LineString\",\"coordinates\":[[-99.16,19.43],[-99.15,19.30]]}}],"
                                    + "\"waypoints\":[{\"name\":\"Origen\"},{\"name\":\"Estadio Azteca\"}]}"))),
            @ApiResponse(responseCode = "400", description = "Coordenadas inválidas", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Estadio inexistente o sin coordenadas", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "422", description = "No existe conexión vial entre los puntos", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public Response rutas(
            @Parameter(description = "Código del estadio destino", example = "EST-012") @QueryParam("estadio") String estadio,
            @Parameter(description = "Latitud del punto de origen", example = "19.4326") @QueryParam("lat") double lat,
            @Parameter(description = "Longitud del punto de origen", example = "-99.1332") @QueryParam("lon") double lon) {
        return Json.respuesta(service.ruta(estadio, lat, lon));
    }
}
