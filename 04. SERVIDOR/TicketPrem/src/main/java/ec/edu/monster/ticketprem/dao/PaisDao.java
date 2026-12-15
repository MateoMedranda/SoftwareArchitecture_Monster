package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Pais;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PaisDao extends BaseDao<Pais, String> {

    public PaisDao() {
        super(Pais.class);
    }
}
