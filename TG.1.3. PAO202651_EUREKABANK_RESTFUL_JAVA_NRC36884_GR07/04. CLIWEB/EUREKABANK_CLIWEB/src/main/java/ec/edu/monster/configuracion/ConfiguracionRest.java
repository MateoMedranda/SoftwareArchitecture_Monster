package ec.edu.monster.configuracion;

import java.net.URI;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfiguracionRest {

    private static final String BASE_LOCAL_DOCKER = "http://127.0.0.1:8080/EUREKABANK-RESTFUL/api";

    private ConfiguracionRest() {
    }

    public static String baseUrl() {
        // La propiedad JVM permite configurar Payara/NetBeans sin reiniciar Windows.
        String configurada = System.getProperty("EUREKABANK_URL");
        if (configurada == null || configurada.isBlank()) configurada = System.getenv("EUREKABANK_URL");
        if (configurada == null || configurada.isBlank()) configurada = desdeArchivo();
        if (configurada != null && !configurada.isBlank()) {
            return normalizar(configurada);
        }
        return BASE_LOCAL_DOCKER;
    }

    private static String desdeArchivo() {
        String ruta = opcion("EUREKABANK_CLIENT_ENV_FILE");
        if (ruta == null) ruta = opcion("ENV_FILE");
        Properties propiedades = new Properties();
        try {
            if (ruta != null) {
                try (Reader reader = Files.newBufferedReader(Path.of(ruta), StandardCharsets.UTF_8)) {
                    propiedades.load(reader);
                }
            } else {
                Path local = Path.of(System.getProperty("user.dir"), ".development.env");
                if (Files.isRegularFile(local)) {
                    try (Reader reader = Files.newBufferedReader(local, StandardCharsets.UTF_8)) {
                        propiedades.load(reader);
                    }
                } else {
                    try (InputStream input = ConfiguracionRest.class.getResourceAsStream("/.development.env")) {
                        if (input != null) propiedades.load(new java.io.InputStreamReader(input, StandardCharsets.UTF_8));
                    }
                }
            }
            return propiedades.getProperty("EUREKABANK_URL");
        } catch (IOException error) {
            throw new IllegalStateException("No se pudo leer el archivo de configuracion REST. Revisa EUREKABANK_CLIENT_ENV_FILE/ENV_FILE.", error);
        }
    }

    private static String opcion(String clave) {
        String valor = System.getProperty(clave);
        if (valor == null || valor.isBlank()) valor = System.getenv(clave);
        return valor == null || valor.isBlank() ? null : valor.strip();
    }

    static String normalizar(String url) {
        URI uri = URI.create(url.strip());
        if ((!"http".equalsIgnoreCase(uri.getScheme()) && !"https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null
                || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("EUREKABANK_URL debe ser una URL HTTP(S) del servidor, contexto o API.");
        }
        String path = uri.getRawPath() == null ? "" : uri.getRawPath().replaceAll("/+$", "");
        if (path.isEmpty()) path = "/EUREKABANK-RESTFUL";
        if (!path.endsWith("/api")) path += "/api";
        return uri.getScheme() + "://" + uri.getRawAuthority() + path;
    }
}
