package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Factura;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class FacturaDao extends BaseDao<Factura, String> {

    public FacturaDao() {
        super(Factura.class);
    }

    public List<Factura> findAllOrderByFechaDesc() {
        return em.createQuery("select f from Factura f order by f.fecha desc", Factura.class)
                .getResultList();
    }

    public List<Factura> findByCliente(String cedula) {
        return em.createQuery("""
                        select f from Factura f
                         where f.clienteCedula = :cedula
                         order by f.fecha desc
                        """, Factura.class)
                .setParameter("cedula", cedula)
                .getResultList();
    }
}
