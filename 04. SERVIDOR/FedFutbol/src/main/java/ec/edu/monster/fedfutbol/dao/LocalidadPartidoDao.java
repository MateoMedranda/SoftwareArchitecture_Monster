package ec.edu.monster.fedfutbol.dao;

import ec.edu.monster.fedfutbol.model.LocalidadPartido;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class LocalidadPartidoDao extends BaseDao<LocalidadPartido, String> {

    public LocalidadPartidoDao() {
        super(LocalidadPartido.class);
    }

    public List<LocalidadPartido> findByPartido(String partidoCodigo) {
        return em.createQuery("""
                        select l from LocalidadPartido l
                         where l.partidoCodigo = :partido
                         order by l.precioBase asc
                        """, LocalidadPartido.class)
                .setParameter("partido", partidoCodigo)
                .getResultList();
    }

    public List<LocalidadPartido> findDisponiblesByPartido(String partidoCodigo) {
        return em.createQuery("""
                        select l from LocalidadPartido l
                         where l.partidoCodigo = :partido
                           and l.disponibilidad > 0
                         order by l.precioBase asc
                        """, LocalidadPartido.class)
                .setParameter("partido", partidoCodigo)
                .getResultList();
    }

    public Optional<LocalidadPartido> findByPartidoAndCodigo(String partidoCodigo, String codigo) {
        return em.createQuery("""
                        select l from LocalidadPartido l
                         where l.partidoCodigo = :partido
                           and l.codigo = :codigo
                        """, LocalidadPartido.class)
                .setParameter("partido", partidoCodigo)
                .setParameter("codigo", codigo)
                .getResultStream()
                .findFirst();
    }

    public int decrementarDisponibilidad(String codigo, int cantidad) {
        int rows = em.createQuery("""
                        update LocalidadPartido l
                           set l.disponibilidad = l.disponibilidad - :cantidad
                         where l.codigo = :codigo
                           and l.disponibilidad >= :cantidad
                        """)
                .setParameter("codigo", codigo)
                .setParameter("cantidad", cantidad)
                .executeUpdate();
        em.clear();
        return rows;
    }
}
