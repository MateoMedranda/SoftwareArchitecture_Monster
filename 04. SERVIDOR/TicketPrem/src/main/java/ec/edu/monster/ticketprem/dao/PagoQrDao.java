package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.PagoQr;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PagoQrDao extends BaseDao<PagoQr, String> {
    public PagoQrDao() {
        super(PagoQr.class);
    }

    public java.util.Optional<PagoQr> findPendingByInvoice(String invoice) {
        return em.createQuery("select p from PagoQr p where p.facturaNumero = :invoice "
                        + "and p.estado = 'PENDIENTE' order by p.fechaCreacion desc", PagoQr.class)
                .setParameter("invoice", invoice).setMaxResults(1).getResultList().stream().findFirst();
    }

    public java.util.List<PagoQr> findExpiredPending(java.time.LocalDateTime now) {
        return em.createQuery("select p from PagoQr p where p.estado = 'PENDIENTE' "
                        + "and p.fechaExpiracion <= :now", PagoQr.class)
                .setParameter("now", now).getResultList();
    }

    public java.util.List<PagoQr> findAllOrdered() {
        return em.createQuery("select p from PagoQr p order by p.fechaCreacion desc", PagoQr.class)
                .getResultList();
    }
}
