package ec.edu.monster.conexion;

import ec.edu.monster.modelos.Agencia;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.SharedCacheMode;
import jakarta.persistence.ValidationMode;
import jakarta.persistence.spi.ClassTransformer;
import jakarta.persistence.spi.PersistenceUnitInfo;
import jakarta.persistence.spi.PersistenceUnitTransactionType;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import javax.sql.DataSource;
import org.hibernate.jpa.HibernatePersistenceProvider;

/**
 * Unidad JPA exclusiva de agencias creada por la aplicacion.
 * Evita META-INF/persistence.xml para que Payara no cree otro EMF con su
 * datasource por defecto ni registre un transformador sobre clases Hibernate.
 */
public final class UnidadPersistenciaAgencias implements PersistenceUnitInfo {
    private final DataSource dataSource;

    private UnidadPersistenciaAgencias(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public static EntityManagerFactory crearFabrica(DataSource dataSource) {
        return new HibernatePersistenceProvider().createContainerEntityManagerFactory(
                new UnidadPersistenciaAgencias(dataSource), Map.of());
    }

    @Override public String getPersistenceUnitName() { return "agenciasPU"; }
    @Override public String getPersistenceProviderClassName() {
        return HibernatePersistenceProvider.class.getName();
    }
    @Override public PersistenceUnitTransactionType getTransactionType() {
        return PersistenceUnitTransactionType.RESOURCE_LOCAL;
    }
    @Override public DataSource getJtaDataSource() { return null; }
    @Override public DataSource getNonJtaDataSource() { return dataSource; }
    @Override public List<String> getMappingFileNames() { return List.of(); }
    @Override public List<URL> getJarFileUrls() { return List.of(); }
    @Override public URL getPersistenceUnitRootUrl() { return null; }
    @Override public List<String> getManagedClassNames() { return List.of(Agencia.class.getName()); }
    @Override public boolean excludeUnlistedClasses() { return true; }
    @Override public SharedCacheMode getSharedCacheMode() { return SharedCacheMode.NONE; }
    @Override public ValidationMode getValidationMode() { return ValidationMode.NONE; }
    @Override public Properties getProperties() {
        Properties propiedades = new Properties();
        propiedades.setProperty("hibernate.hbm2ddl.auto", "validate");
        propiedades.setProperty("hibernate.show_sql", "false");
        propiedades.setProperty("hibernate.archive.autodetection", "none");
        propiedades.setProperty("hibernate.jdbc.time_zone", "America/Guayaquil");
        return propiedades;
    }
    @Override public String getPersistenceXMLSchemaVersion() { return "3.0"; }
    @Override public ClassLoader getClassLoader() { return Agencia.class.getClassLoader(); }
    @Override public void addTransformer(ClassTransformer transformer) {
        // La entidad usa acceso de campo sin enhancement; no instrumentar el classloader de Payara.
    }
    @Override public ClassLoader getNewTempClassLoader() { return getClassLoader(); }
}
