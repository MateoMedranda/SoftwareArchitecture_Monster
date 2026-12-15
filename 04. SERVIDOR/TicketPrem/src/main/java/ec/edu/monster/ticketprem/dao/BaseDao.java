package ec.edu.monster.ticketprem.dao;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import ec.edu.monster.ticketprem.config.TicketEntityManager;

import java.util.List;
import java.util.Optional;

public abstract class BaseDao<T, K> {

    @Inject
    @TicketEntityManager
    protected EntityManager em;

    private final Class<T> type;

    protected BaseDao(Class<T> type) {
        this.type = type;
    }

    public List<T> findAll() {
        return em.createQuery("select e from " + type.getSimpleName() + " e", type)
                .getResultList();
    }

    public Optional<T> findById(K id) {
        return Optional.ofNullable(em.find(type, id));
    }

    public boolean existsById(K id) {
        return em.find(type, id) != null;
    }

    public T save(T entity) {
        return em.merge(entity);
    }

    public void delete(T entity) {
        em.remove(em.contains(entity) ? entity : em.merge(entity));
    }

    protected Class<T> getType() {
        return type;
    }
}
