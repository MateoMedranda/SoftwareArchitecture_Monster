package ec.edu.monster.fedfutbol.dao;

import ec.edu.monster.fedfutbol.model.AsientoPartido;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class AsientoPartidoDao extends BaseDao<AsientoPartido, String> {

    public AsientoPartidoDao() {
        super(AsientoPartido.class);
    }

    public List<AsientoPartido> findByLocalidad(String localidadPartidoCodigo) {
        return em.createQuery("""
                        select a from AsientoPartido a
                         where a.localidadPartidoCodigo = :localidad
                         order by a.fila asc, a.numero asc
                        """, AsientoPartido.class)
                .setParameter("localidad", localidadPartidoCodigo)
                .getResultList();
    }
}
