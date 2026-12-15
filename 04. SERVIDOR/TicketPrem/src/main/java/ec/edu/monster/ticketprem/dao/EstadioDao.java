package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Estadio;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class EstadioDao extends BaseDao<Estadio, String> {

    public EstadioDao() {
        super(Estadio.class);
    }

    public List<Estadio> findByPais(String paisCodigo) {
        return em.createQuery("""
                        select e from Estadio e
                         where e.paisCodigo = :pais
                         order by e.nombre asc
                        """, Estadio.class)
                .setParameter("pais", paisCodigo)
                .getResultList();
    }
}
