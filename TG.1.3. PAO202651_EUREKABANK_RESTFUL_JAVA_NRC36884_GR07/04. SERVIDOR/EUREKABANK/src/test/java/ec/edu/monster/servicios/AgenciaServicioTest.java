package ec.edu.monster.servicios;

import ec.edu.monster.modelos.Agencia;
import ec.edu.monster.modelos.DTO.AgenciaDTO;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class AgenciaServicioTest {
    @Test
    void excluyeInactivasNulasYFueraDeRangoSinPerderLasAgenciasValidas() {
        Agencia valida = agencia(1, "-0.1806530", "-78.4678340", Agencia.Estado.ACTIVA);
        Agencia inactiva = agencia(2, "-0.1806530", "-78.4678340", Agencia.Estado.INACTIVA);
        Agencia sinLatitud = agencia(3, null, "-78.4678340", Agencia.Estado.ACTIVA);
        Agencia latitudFuera = agencia(4, "90.0000001", "-78.4678340", Agencia.Estado.ACTIVA);
        Agencia longitudFuera = agencia(5, "-0.1806530", "-180.0000001", Agencia.Estado.ACTIVA);
        List<AgenciaDTO> resultado = new AgenciaServicio().convertirValidas(
                List.of(valida, inactiva, sinLatitud, latitudFuera, longitudFuera));
        assertEquals(List.of(1L), resultado.stream().map(AgenciaDTO::getId).toList());
        assertEquals(new BigDecimal("-0.1806530"), resultado.get(0).getLatitud());
        assertEquals(new BigDecimal("-78.4678340"), resultado.get(0).getLongitud());
    }

    @Test
    void aceptaCoordenadasLimiteYCeroYDevuelveListaVaciaCuandoNoHayAgencias() {
        Agencia norte = agencia(1, "90", "180", Agencia.Estado.ACTIVA);
        Agencia sur = agencia(2, "-90", "-180", Agencia.Estado.ACTIVA);
        Agencia cero = agencia(3, "0", "0", Agencia.Estado.ACTIVA);
        AgenciaServicio servicio = new AgenciaServicio();
        assertEquals(3, servicio.convertirValidas(List.of(norte, sur, cero)).size());
        assertEquals(List.of(), servicio.convertirValidas(List.of()));
    }

    private Agencia agencia(long id, String latitud, String longitud, Agencia.Estado estado) {
        Agencia agencia = new Agencia();
        agencia.setId(id);
        agencia.setEstado(estado);
        agencia.setLatitud(latitud == null ? null : new BigDecimal(latitud));
        agencia.setLongitud(longitud == null ? null : new BigDecimal(longitud));
        return agencia;
    }
}
