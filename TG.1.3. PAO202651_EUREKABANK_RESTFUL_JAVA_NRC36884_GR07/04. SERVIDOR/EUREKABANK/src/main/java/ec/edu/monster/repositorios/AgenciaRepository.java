package ec.edu.monster.repositorios;

import ec.edu.monster.conexion.PersistenciaAgencias;
import ec.edu.monster.modelos.Agencia;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import java.util.List;

@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class AgenciaRepository {
    @EJB
    private PersistenciaAgencias persistencia;

    public List<Agencia> listarActivas() {
        try (EntityManager gestor = persistencia.crearEntityManager()) {
            return consultarActivas(gestor);
        }
    }

    /** Consulta comun a ejecucion en Payara y prueba de integracion MySQL. */
    public static List<Agencia> consultarActivas(EntityManager gestor) {
        return gestor.createQuery("SELECT a FROM Agencia a WHERE a.estado = :estado "
                + "ORDER BY a.nombre, a.id", Agencia.class)
                .setParameter("estado", Agencia.Estado.ACTIVA)
                .getResultList();
    }
}
