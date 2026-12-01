package ec.edu.monster.repositorios;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import ec.edu.monster.conexion.UnidadPersistenciaAgencias;
import ec.edu.monster.modelos.Agencia;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** Opt-in, solo lectura: EUREKABANK_TEST_MYSQL_URL, _USER y _PASSWORD. */
class AgenciaMySqlTest {
    @Test
    void validaMapeoYConsultaLasMismasAgenciasActivasQueMySql() throws Exception {
        String url = System.getenv("EUREKABANK_TEST_MYSQL_URL");
        assumeTrue(url != null && !url.isBlank(), "MySQL de integracion no configurado");
        HikariConfig configuracion = new HikariConfig();
        configuracion.setJdbcUrl(url);
        configuracion.setUsername(System.getenv("EUREKABANK_TEST_MYSQL_USER"));
        configuracion.setPassword(System.getenv("EUREKABANK_TEST_MYSQL_PASSWORD"));
        configuracion.setMaximumPoolSize(2);
        try (HikariDataSource pool = new HikariDataSource(configuracion);
                EntityManagerFactory fabrica = UnidadPersistenciaAgencias.crearFabrica(pool);
                EntityManager gestor = fabrica.createEntityManager();
                Connection conexion = pool.getConnection();
                ResultSet filas = conexion.createStatement().executeQuery(
                        "SELECT COUNT(*) FROM agencias WHERE estado = 'ACTIVA'")) {
            List<Agencia> activas = AgenciaRepository.consultarActivas(gestor);
            filas.next();
            assertEquals(filas.getLong(1), activas.size());
            assertTrue(activas.stream().allMatch(a -> a.getEstado() == Agencia.Estado.ACTIVA));
        }
    }
}
