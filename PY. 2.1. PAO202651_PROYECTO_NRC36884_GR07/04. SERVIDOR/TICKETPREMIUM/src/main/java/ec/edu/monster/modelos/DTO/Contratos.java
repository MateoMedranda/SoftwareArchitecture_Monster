package ec.edu.monster.modelos.DTO;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Contratos de entrada/salida de la API TicketPremium")
public final class Contratos {
    @Schema(description = "Credenciales de inicio de sesión")
    public record Login(
            @Schema(description = "Usuario asignado al cliente", example = "CLIENTE1") String usuario,
            @Schema(description = "Contraseña del cliente", example = "MONSTER9") String password) {
    }

    @Schema(description = "Datos para registrar un cliente")
    public record Registro(
            @Schema(description = "Cédula del cliente (mínimo 5 caracteres)", example = "0102030405") String Cedula,
            @Schema(description = "Nombres", example = "Ana") String Nombre,
            @Schema(description = "Apellidos", example = "Pérez") String Apellido,
            @Schema(description = "Fecha de nacimiento ISO yyyy-MM-dd", example = "1995-05-20") String FechaNacimiento,
            @Schema(description = "Género", allowableValues = {"MASCULINO", "FEMENINO", "OTRO"}, example = "FEMENINO") String Genero,
            @Schema(description = "Correo electrónico", example = "ana@example.com") String Email,
            @Schema(description = "Contraseña de al menos 8 caracteres", example = "ClaveSegura1") String Password) {
    }

    @Schema(description = "Asiento seleccionado y su ocupante")
    public record Seleccion(
            @Schema(description = "Código del asiento", example = "PAR-001-EST-012-GN-A01") String Asiento,
            @Schema(description = "Nombre del ocupante", example = "Ana Pérez") String Ocupante) {
    }

    @Schema(description = "Solicitud de compra de boletas")
    public record Compra(
            @Schema(description = "Clave idempotente de la compra (máximo 80 caracteres)", example = "compra-001") String Clave,
            @Schema(description = "Método de pago", allowableValues = {"EFECTIVO", "CREDITO", "QR"}, example = "EFECTIVO") String Metodo,
            @Schema(description = "Plazo en meses para crédito (3 a 18)", example = "6") int Plazo,
            @Schema(description = "Asientos a comprar") List<Seleccion> Asientos,
            @Schema(description = "Token del QR cuando el método es QR", example = "AB12...64_HEX") String QrToken,
            @Schema(description = "Cuenta bancaria de origen cuando el método es QR", example = "DEMO-001") String CuentaOrigen) {
    }

    @Schema(description = "Asientos a reservar temporalmente")
    public record Reserva(
            @Schema(description = "Códigos de asiento (1 a 30 distintos)", example = "[\"PAR-001-EST-012-GN-A01\"]") List<String> Asientos) {
    }

    @Schema(description = "Contenido del QR escaneado (token o URL)")
    public record Contenido(
            @Schema(description = "Token de 64 caracteres hexadecimales o URL del QR", example = "AB12...64_HEX") String Contenido) {
    }

    @Schema(description = "Confirmación del débito de un pago QR")
    public record Confirmacion(
            @Schema(description = "Token o URL del QR", example = "AB12...64_HEX") String Contenido,
            @Schema(description = "Cuenta bancaria de origen del cliente", example = "DEMO-001") String CuentaOrigen) {
    }

    @Schema(description = "Venta confirmada por la Federación")
    public record Venta(
            @Schema(description = "Cédula del cliente que compra", example = "0102030405") String Cedula,
            @Schema(description = "Compra a registrar") Compra Compra) {
    }

    @Schema(description = "Resultado de la evaluación de crédito")
    public record Evaluacion(
            @Schema(description = "Indica si el cliente es sujeto de crédito", example = "true") boolean aprobado,
            @Schema(description = "Cupo máximo aprobado en USD", example = "300.00") BigDecimal maximo,
            @Schema(description = "Motivo o detalle de la evaluación", example = "Sujeto de crédito") String motivo) {
    }
}
