package ec.edu.monster;

import ec.edu.monster.recursos.*;
import io.swagger.v3.jaxrs2.integration.resources.OpenApiResource;
import io.swagger.v3.oas.integration.SwaggerConfiguration;
import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import java.util.Set;

@ApplicationPath("api")
public class JakartaRestConfiguration extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(
                TicketRecurso.class,
                AutenticacionRecurso.class,
                PartidosRecurso.class,
                PagosRecurso.class,
                MashupRecurso.class,
                AdministracionRecurso.class,
                BancoRecurso.class,
                FifaRecurso.class,
                ManejadorErroresRest.class);
    }

    @Override
    public Set<Object> getSingletons() {
        OpenApiResource openApi = new OpenApiResource();
        openApi.setOpenApiConfiguration(new SwaggerConfiguration()
                .resourcePackages(Set.of("ec.edu.monster.recursos"))
                .prettyPrint(true));
        return Set.of(openApi);
    }
}
