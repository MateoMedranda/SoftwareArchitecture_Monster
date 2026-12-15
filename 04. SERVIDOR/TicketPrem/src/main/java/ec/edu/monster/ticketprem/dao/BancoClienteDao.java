package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.BancoCliente;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.Optional;

@ApplicationScoped
public class BancoClienteDao extends BaseDao<BancoCliente, String> {

    public BancoClienteDao() {
        super(BancoCliente.class);
    }

    public Optional<BancoCliente> findByCedula(String cedula) {
        return em.createQuery("""
                        select c from BancoCliente c
                         where c.cedula = :cedula
                        """, BancoCliente.class)
                .setParameter("cedula", cedula)
                .getResultStream()
                .findFirst();
    }
}
