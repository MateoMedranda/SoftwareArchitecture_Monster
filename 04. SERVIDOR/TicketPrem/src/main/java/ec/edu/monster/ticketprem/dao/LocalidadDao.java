package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Localidad;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class LocalidadDao extends BaseDao<Localidad, String> {

    public LocalidadDao() {
        super(Localidad.class);
    }

    public List<Localidad> findByEstadio(String estadioCodigo) {
        return em.createQuery("""
                        select l from Localidad l
                         where l.estadioCodigo = :estadio
                         order by l.precioBase asc
                        """, Localidad.class)
                .setParameter("estadio", estadioCodigo)
                .getResultList();
    }
}
