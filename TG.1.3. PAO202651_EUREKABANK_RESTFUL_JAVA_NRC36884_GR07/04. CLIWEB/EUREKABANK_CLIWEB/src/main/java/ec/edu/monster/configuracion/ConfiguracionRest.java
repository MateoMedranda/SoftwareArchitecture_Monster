package ec.edu.monster.configuracion;

import java.net.URI;

public final class ConfiguracionRest {

    private static final String BASE_LOCAL_DOCKER = "http://127.0.0.1:8080/EUREKABANK-RESTFUL/api";

    private ConfiguracionRest() {
    }

    public static String baseUrl() {
        // La propiedad JVM permite configurar Payara/NetBeans sin reiniciar Windows.
        String configurada = System.getProperty("EUREKABANK_URL");
        if (configurada == null || configurada.isBlank()) configurada = System.getenv("EUREKABANK_URL");
        if (configurada != null && !configurada.isBlank()) {
            return normalizar(configurada);
        }
        return BASE_LOCAL_DOCKER;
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
