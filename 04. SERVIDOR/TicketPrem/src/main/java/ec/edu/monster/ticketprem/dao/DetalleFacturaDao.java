package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.DetalleFactura;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class DetalleFacturaDao extends BaseDao<DetalleFactura, Integer> {

    public DetalleFacturaDao() {
        super(DetalleFactura.class);
    }

    public List<DetalleFactura> findByFactura(String facturaNumero) {
        return em.createQuery("""
                        select d from DetalleFactura d
                         where d.facturaNumero = :factura
                         order by d.id asc
                        """, DetalleFactura.class)
                .setParameter("factura", facturaNumero)
                .getResultList();
    }

    @SuppressWarnings("unchecked")
    public List<Object[]> resumenVentasPorPartido(String partidoCodigo) {
        return em.createNativeQuery("""
                        SELECT a.PartidoCodigo, a.LocalidadCodigo, l.Descripcion,
                               COUNT(d.Id), SUM(d.PrecioUnitario)
                          FROM DetallesFactura d
                          JOIN Asientos a    ON a.Codigo = d.AsientoCodigo
                          JOIN Localidades l ON l.Codigo = a.LocalidadCodigo
                         WHERE a.PartidoCodigo = :partido
                         GROUP BY a.PartidoCodigo, a.LocalidadCodigo, l.Descripcion
                         ORDER BY l.Descripcion
                        """)
                .setParameter("partido", partidoCodigo)
                .getResultList();
    }
}
