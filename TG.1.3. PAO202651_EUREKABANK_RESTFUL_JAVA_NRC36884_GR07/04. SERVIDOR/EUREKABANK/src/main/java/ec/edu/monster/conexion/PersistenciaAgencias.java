package ec.edu.monster.conexion;

import jakarta.annotation.PreDestroy;
import jakarta.ejb.DependsOn;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

/** EMF compartido y lazy; cada peticion usa su propio EntityManager. */
@Singleton
@DependsOn("ConexionBDD")
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class PersistenciaAgencias {
    @EJB
    private ConexionBDD conexion;
    private EntityManagerFactory fabrica;

    // El bloqueo WRITE por defecto del Singleton serializa creacion/cierre del EMF.
    public EntityManager crearEntityManager() {
        if (fabrica == null || !fabrica.isOpen()) {
            fabrica = UnidadPersistenciaAgencias.crearFabrica(conexion.getDataSource());
            if (fabrica == null) {
                throw new IllegalStateException("No se encontro la unidad de persistencia de agencias.");
            }
        }
        return fabrica.createEntityManager();
    }

    @PreDestroy
    private void cerrar() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
    }
}
