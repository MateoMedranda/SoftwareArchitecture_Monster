package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Partido;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class PartidoDao extends BaseDao<Partido, String> {

    public PartidoDao() {
        super(Partido.class);
    }

    public List<Partido> findDisponibles(LocalDateTime fecha) {
        return em.createQuery("""
                        select p from Partido p
                         where p.fechaHora >= :fecha
                         order by p.fechaHora asc
                        """, Partido.class)
                .setParameter("fecha", fecha)
                .getResultList();
    }
}
