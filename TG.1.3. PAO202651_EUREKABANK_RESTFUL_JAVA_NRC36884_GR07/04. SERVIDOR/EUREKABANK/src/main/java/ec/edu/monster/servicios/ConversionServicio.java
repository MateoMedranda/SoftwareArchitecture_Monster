package ec.edu.monster.servicios;

import ec.edu.monster.configuracion.TokenGenerador;
import ec.edu.monster.controladores.TokenFiltro;
import ec.edu.monster.integraciones.FrankfurterClient;
import ec.edu.monster.modelos.DTO.ConversionDTO;
import ec.edu.monster.modelos.Respuestas.LoginExcepcion;
import ec.edu.monster.modelos.Respuestas.RespuestaError;
import ec.edu.monster.modelos.Respuestas.TransaccionExcepcion;
import io.jsonwebtoken.Claims;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Stateless
public class ConversionServicio {

    @EJB private TokenGenerador tokenGenerador;
    private final FrankfurterClient frankfurter = new FrankfurterClient();

    public ConversionDTO convertir(String token, BigDecimal importe, String origen,
            String destino) throws TransaccionExcepcion {
        validarToken(token);
        if (importe == null || importe.compareTo(BigDecimal.ZERO) < 0) {
            throw error("IMPORTE_INVALIDO", "El importe debe ser mayor o igual a cero.", "importe");
        }
        String base = normalizarMoneda(origen, "origen");
        String cotizada = normalizarMoneda(destino, "destino");

        if (base.equals(cotizada)) {
            BigDecimal valor = importe.setScale(2, RoundingMode.HALF_UP);
            return new ConversionDTO(importe, base, cotizada, BigDecimal.ONE,
                    valor, LocalDate.now().toString());
        }
        try {
            FrankfurterClient.Cotizacion cotizacion = frankfurter.obtenerTasa(base, cotizada);
            BigDecimal resultado = importe.multiply(cotizacion.tasa())
                    .setScale(2, RoundingMode.HALF_UP);
            return new ConversionDTO(importe, base, cotizada,
                    cotizacion.tasa(), resultado, cotizacion.fecha());
        } catch (FrankfurterClient.FrankfurterException e) {
            if (e.getStatusCode() == 400 || e.getStatusCode() == 404 || e.getStatusCode() == 422) {
                throw error("MONEDA_NO_SOPORTADA", "Frankfurter no dispone de esa cotización.", "origen/destino");
            }
            throw error("SERVICIO_EXTERNO_NO_DISPONIBLE", "No se pudo consultar Frankfurter.", null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw error("SERVICIO_EXTERNO_INTERRUMPIDO", "La consulta de cotización fue interrumpida.", null);
        } catch (Exception e) {
            throw error("SERVICIO_EXTERNO_NO_DISPONIBLE", "No se pudo consultar Frankfurter.", null);
        }
    }

    private void validarToken(String token) throws TransaccionExcepcion {
        try {
            Claims claims = TokenFiltro.verificar(token, tokenGenerador);
            if (claims == null) throw new IllegalStateException("Token inválido");
        } catch (LoginExcepcion e) {
            throw new TransaccionExcepcion(e.getMessage(), e.getFaultInfo());
        }
    }

    private String normalizarMoneda(String codigo, String campo) throws TransaccionExcepcion {
        if (codigo == null || !codigo.trim().matches("(?i)[a-z]{3}")) {
            throw error("MONEDA_INVALIDA", "Indique un código ISO de moneda de tres letras.", campo);
        }
        return codigo.trim().toUpperCase(java.util.Locale.ROOT);
    }

    private TransaccionExcepcion error(String codigo, String mensaje, String detalle) {
        return new TransaccionExcepcion(mensaje, new RespuestaError(codigo, mensaje, detalle));
    }
}
