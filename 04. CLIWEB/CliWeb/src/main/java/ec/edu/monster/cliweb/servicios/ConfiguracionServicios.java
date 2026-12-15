package ec.edu.monster.cliweb.servicios;

/** URLs de los dos servicios REST del proyecto. Se pueden sobrescribir por entorno. */
public final class ConfiguracionServicios {
    public static final String FED_FUTBOL = System.getenv().getOrDefault("FED_FUTBOL_URL", "http://localhost:8082/api");
    public static final String TICKET_PREM = System.getenv().getOrDefault("TICKET_PREM_URL", "http://localhost:8083/api");
    private ConfiguracionServicios() { }
}
