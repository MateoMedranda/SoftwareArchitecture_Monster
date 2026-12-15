package ec.edu.monster.ticketprem.service;

import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;

import java.util.logging.Level;
import java.util.logging.Logger;

@Singleton
@Startup
public class PagoQrExpiryJob {
    private static final Logger LOG = Logger.getLogger(PagoQrExpiryJob.class.getName());

    @Inject PagoQrService pagoQrService;

    @Schedule(second = "0", minute = "*/1", hour = "*")
    public void liberarReservasVencidas() {
        try {
            pagoQrService.expirarPendientes();
        } catch (RuntimeException ex) {
            LOG.log(Level.WARNING, "No se pudieron liberar todas las reservas QR vencidas.", ex);
        }
    }
}
