package ec.edu.monster.ticketprem.config;

import com.mysql.cj.jdbc.MysqlDataSource;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.enterprise.inject.Disposes;
import jakarta.enterprise.inject.Produces;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

@ApplicationScoped
public class EntityManagerProducer {

    private static final String UNIT_NAME = "ticketPU";
    private static final String DEFAULT_DB_URL = "jdbc:mysql://mysql-28ed9d7e-arquitectura-7.k.aivencloud.com:10581/defaultdb?sslMode=REQUIRED&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private EntityManagerFactory emf;

    @PostConstruct
    void init() {
        Map<String, Object> properties = new HashMap<>();
        MysqlDataSource dataSource = new MysqlDataSource();
        dataSource.setURL(setting("DB_URL", DEFAULT_DB_URL));
        dataSource.setUser(setting("DB_USERNAME", "avnadmin"));
        dataSource.setPassword(requiredSetting("DB_PASSWORD"));
        try {
            dataSource.setFallbackToSystemKeyStore(false);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo configurar TLS para Aiven.", e);
        }
        properties.put("jakarta.persistence.nonJtaDataSource", dataSource);
        properties.put("eclipselink.ddl-generation", "none");
        emf = Persistence.createEntityManagerFactory(UNIT_NAME, properties);
    }

    @Produces
    @TicketEntityManager
    @RequestScoped
    public EntityManager createEntityManager() {
        return emf.createEntityManager();
    }

    public void closeEntityManager(@Disposes @TicketEntityManager EntityManager em) {
        if (em != null && em.isOpen()) {
            em.close();
        }
    }

    @PreDestroy
    void shutdown() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }

    private String setting(String name, String defaultValue) {
        String value = System.getProperty(name);
        if (value == null || value.isBlank()) value = System.getenv(name);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }

    private String requiredSetting(String name) {
        String value = setting(name, null);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Falta configurar " + name
                    + " en las opciones JVM o variables de entorno de Payara.");
        }
        return value;
    }
}
