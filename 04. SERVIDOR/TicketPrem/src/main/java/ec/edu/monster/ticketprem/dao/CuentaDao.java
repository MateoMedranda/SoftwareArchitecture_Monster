package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Cuenta;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class CuentaDao extends BaseDao<Cuenta, String> {

    public CuentaDao() {
        super(Cuenta.class);
    }

    public List<Cuenta> findByClienteId(String clienteId) {
        return em.createQuery("""
                        select c from Cuenta c
                         where c.clienteId = :clienteId
                        """, Cuenta.class)
                .setParameter("clienteId", clienteId)
                .getResultList();
    }
}
