package ec.edu.monster.fedfutbol.dao;

import ec.edu.monster.fedfutbol.model.PartidoFutbol;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class PartidoFutbolDao extends BaseDao<PartidoFutbol, String> {

    public PartidoFutbolDao() {
        super(PartidoFutbol.class);
    }

    public List<PartidoFutbol> findDisponibles(LocalDateTime fecha) {
        return em.createQuery("""
                        select p from PartidoFutbol p
                         where p.fechaHora >= :fecha
                         order by p.fechaHora asc
                        """, PartidoFutbol.class)
                .setParameter("fecha", fecha)
                .getResultList();
    }
}
