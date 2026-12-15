package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Asiento;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class AsientoDao extends BaseDao<Asiento, String> {

    public AsientoDao() {
        super(Asiento.class);
    }

    public List<Asiento> findByPartido(String partidoCodigo) {
        return em.createQuery("""
                        select a from Asiento a
                         where a.partidoCodigo = :partido
                         order by a.localidadCodigo asc, a.fila asc, a.numero asc
                        """, Asiento.class)
                .setParameter("partido", partidoCodigo)
                .getResultList();
    }

    public List<Asiento> findByPartidoAndEstado(String partidoCodigo, String estado) {
        return em.createQuery("""
                        select a from Asiento a
                         where a.partidoCodigo = :partido
                           and a.estado = :estado
                         order by a.localidadCodigo asc, a.fila asc, a.numero asc
                        """, Asiento.class)
                .setParameter("partido", partidoCodigo)
                .setParameter("estado", estado)
                .getResultList();
    }

    public List<Asiento> findByPartidoAndLocalidad(String partidoCodigo, String localidadCodigo) {
        return em.createQuery("""
                        select a from Asiento a
                         where a.partidoCodigo = :partido
                           and a.localidadCodigo = :localidad
                         order by a.fila asc, a.numero asc
                        """, Asiento.class)
                .setParameter("partido", partidoCodigo)
                .setParameter("localidad", localidadCodigo)
                .getResultList();
    }
}
