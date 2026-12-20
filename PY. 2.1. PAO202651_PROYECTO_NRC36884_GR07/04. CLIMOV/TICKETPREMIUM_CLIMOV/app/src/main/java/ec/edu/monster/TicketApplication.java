package ec.edu.monster;
import android.app.Application;import ec.edu.monster.controladores.TicketControlador;import ec.edu.monster.configuracion.ConfiguracionRest;
public class TicketApplication extends Application {public static TicketApplication instance;public final TicketControlador controlador=new TicketControlador();public void onCreate(){super.onCreate();androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES);instance=this;ConfiguracionRest.context=this;}}

