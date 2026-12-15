package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Credito;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class CreditoDao extends BaseDao<Credito, Integer> {

    public CreditoDao() {
        super(Credito.class);
    }

    public List<Credito> findVigentesByCliente(String clienteId) {
        return em.createQuery("""
                        select c from Credito c
                         where c.clienteId = :clienteId
                           and c.estado in ('APROBADO', 'VIGENTE')
                        """, Credito.class)
                .setParameter("clienteId", clienteId)
                .getResultList();
    }

    public List<Credito> findByCliente(String clienteId) {
        return em.createQuery("""
                        select c from Credito c
                         where c.clienteId = :clienteId
                         order by c.fechaAprobacion desc
                        """, Credito.class)
                .setParameter("clienteId", clienteId)
                .getResultList();
    }
}
