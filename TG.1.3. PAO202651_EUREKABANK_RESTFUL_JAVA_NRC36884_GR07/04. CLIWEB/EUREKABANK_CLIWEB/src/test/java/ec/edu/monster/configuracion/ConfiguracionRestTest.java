package ec.edu.monster.configuracion;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConfiguracionRestTest {
    @Test void aceptaHostContextoYApiSinDuplicarElContexto() {
        String expected = "http://localhost:9080/EUREKABANK-RESTFUL/api";
        assertEquals(expected, ConfiguracionRest.normalizar("http://localhost:9080"));
        assertEquals(expected, ConfiguracionRest.normalizar("http://localhost:9080/"));
        assertEquals(expected, ConfiguracionRest.normalizar("http://localhost:9080/EUREKABANK-RESTFUL"));
        assertEquals(expected, ConfiguracionRest.normalizar("http://localhost:9080/EUREKABANK-RESTFUL/"));
        assertEquals(expected, ConfiguracionRest.normalizar("  http://localhost:9080/EUREKABANK-RESTFUL/api/  "));
        assertEquals("https://banco.example/otro-contexto/api", ConfiguracionRest.normalizar("https://banco.example/otro-contexto"));
    }

    @Test void rechazaDireccionesQueNoSonUnaBaseHttp() {
        for (String url : new String[]{"file:///tmp/a", "localhost:9080", "https://user:secret@banco.example", "https://banco.example?x=1", "https://banco.example/#panel"}) {
            assertThrows(IllegalArgumentException.class, () -> ConfiguracionRest.normalizar(url));
        }
    }

    @Test void permiteConfigurarLaConexionConUnaPropiedadDePayara() {
        String previous = System.getProperty("EUREKABANK_URL");
        try {
            System.setProperty("EUREKABANK_URL", "http://localhost:18080/EUREKABANK-RESTFUL");
            assertEquals("http://localhost:18080/EUREKABANK-RESTFUL/api", ConfiguracionRest.baseUrl());
        } finally {
            if (previous == null) System.clearProperty("EUREKABANK_URL");
            else System.setProperty("EUREKABANK_URL", previous);
        }
    }
}
