package ec.edu.monster.ticketprem.dao;

import ec.edu.monster.ticketprem.model.Cliente;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ClienteDao extends BaseDao<Cliente, String> {

    public ClienteDao() {
        super(Cliente.class);
    }
}
