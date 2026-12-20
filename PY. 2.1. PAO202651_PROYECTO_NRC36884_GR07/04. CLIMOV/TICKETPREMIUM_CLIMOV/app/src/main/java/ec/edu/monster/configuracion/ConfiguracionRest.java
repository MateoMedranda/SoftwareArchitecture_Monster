package ec.edu.monster.configuracion;
import android.content.Context;import ec.edu.monster.ticketpremium.restful.BuildConfig;
public final class ConfiguracionRest{public static Context context;public static String url(){return context.getSharedPreferences("servidor",0).getString("url",BuildConfig.API_URL);}public static void guardar(String url){context.getSharedPreferences("servidor",0).edit().putString("url",url).apply();}private ConfiguracionRest(){}}

