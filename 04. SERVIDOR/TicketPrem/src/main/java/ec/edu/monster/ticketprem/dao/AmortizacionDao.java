package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Amortizacion;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class AmortizacionDao extends BaseDao<Amortizacion, Integer> {

    public AmortizacionDao() {
        super(Amortizacion.class);
    }

    public List<Amortizacion> findByCredito(Integer creditoCodigo) {
        return em.createQuery("""
                        select a from Amortizacion a
                         where a.creditoCodigo = :credito
                         order by a.numeroCuota asc
                        """, Amortizacion.class)
                .setParameter("credito", creditoCodigo)
                .getResultList();
    }
}
