package ec.edu.monster.ticketprem.config;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.function.Supplier;

@ApplicationScoped
public class TxService {

    @Inject
    @TicketEntityManager
    EntityManager em;

    public <T> T inTransaction(Supplier<T> action) {
        EntityTransaction tx = em.getTransaction();
        boolean startedHere = !tx.isActive();
        if (startedHere) {
            tx.begin();
        }
        try {
            T result = action.get();
            if (startedHere) {
                tx.commit();
            }
            return result;
        } catch (RuntimeException ex) {
            if (startedHere && tx.isActive()) {
                tx.rollback();
            }
            throw ex;
        }
    }

    public void inTransaction(Runnable action) {
        inTransaction(() -> {
            action.run();
            return null;
        });
    }
}
