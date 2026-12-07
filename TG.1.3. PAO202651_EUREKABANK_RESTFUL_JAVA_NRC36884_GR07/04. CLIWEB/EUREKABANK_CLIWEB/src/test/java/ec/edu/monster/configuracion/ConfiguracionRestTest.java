package ec.edu.monster.configuracion;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ConfiguracionRestTest {
    @TempDir Path temporal;

    @Test void leeLaUrlDelArchivoExternoYRespetaLaPropiedadJvm() throws Exception {
        Path archivo = temporal.resolve(".development.env");
        Files.writeString(archivo, "# Perfil de prueba\nEUREKABANK_URL=http://localhost:9080/EUREKABANK-RESTFUL\n");
        String anteriorArchivo = System.getProperty("EUREKABANK_CLIENT_ENV_FILE");
        String anteriorUrl = System.getProperty("EUREKABANK_URL");
        try {
            System.setProperty("EUREKABANK_CLIENT_ENV_FILE", archivo.toString());
            System.clearProperty("EUREKABANK_URL");
            if (System.getenv("EUREKABANK_URL") == null || System.getenv("EUREKABANK_URL").isBlank()) {
                assertEquals("http://localhost:9080/EUREKABANK-RESTFUL/api", ConfiguracionRest.baseUrl());
            }
            System.setProperty("EUREKABANK_URL", "http://localhost:18080");
            assertEquals("http://localhost:18080/EUREKABANK-RESTFUL/api", ConfiguracionRest.baseUrl());
        } finally {
            restaurar("EUREKABANK_CLIENT_ENV_FILE", anteriorArchivo);
            restaurar("EUREKABANK_URL", anteriorUrl);
        }
    }

    @Test void informaArchivoExplicitoInexistenteSinUsarOtraConexion() {
        String anteriorArchivo = System.getProperty("EUREKABANK_CLIENT_ENV_FILE");
        String anteriorUrl = System.getProperty("EUREKABANK_URL");
        try {
            System.clearProperty("EUREKABANK_URL");
            System.setProperty("EUREKABANK_CLIENT_ENV_FILE", temporal.resolve("ausente.env").toString());
            if (System.getenv("EUREKABANK_URL") == null || System.getenv("EUREKABANK_URL").isBlank()) {
                assertThrows(IllegalStateException.class, ConfiguracionRest::baseUrl);
            }
        } finally {
            restaurar("EUREKABANK_CLIENT_ENV_FILE", anteriorArchivo);
            restaurar("EUREKABANK_URL", anteriorUrl);
        }
    }

    private static void restaurar(String clave, String valor) {
        if (valor == null) System.clearProperty(clave);
        else System.setProperty(clave, valor);
    }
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
