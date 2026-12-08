package ec.edu.monster.servicios;

import ec.edu.monster.modelos.Agencia;
import ec.edu.monster.modelos.DTO.AgenciaDTO;
import ec.edu.monster.repositorios.AgenciaRepository;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

@Stateless
@TransactionAttribute(TransactionAttributeType.NOT_SUPPORTED)
public class AgenciaServicio {
    private static final Logger LOG = Logger.getLogger(AgenciaServicio.class.getName());
    @EJB
    private AgenciaRepository repositorio;

    public List<AgenciaDTO> listarActivas() {
        return convertirValidas(repositorio.listarActivas());
    }

    List<AgenciaDTO> convertirValidas(List<Agencia> agencias) {
        List<AgenciaDTO> resultado = new ArrayList<>();
        for (Agencia agencia : agencias) {
            if (agencia.getEstado() != Agencia.Estado.ACTIVA) {
                continue;
            }
            if (!coordenadaValida(agencia.getLatitud(), 90)
                    || !coordenadaValida(agencia.getLongitud(), 180)) {
                LOG.warning("Se excluye agencia id=" + agencia.getId() + " por coordenadas invalidas.");
                continue;
            }
            resultado.add(new AgenciaDTO(agencia));
        }
        return resultado;
    }

    private boolean coordenadaValida(BigDecimal valor, int limite) {
        return valor != null && valor.abs().compareTo(BigDecimal.valueOf(limite)) <= 0;
    }
}
