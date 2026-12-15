package ec.edu.monster.controladores
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import ec.edu.monster.modelos.*
import ec.edu.monster.servicios.ApiService
import org.json.JSONObject
import java.util.concurrent.Executors

class TicketViewModel(fedUrl:String=ec.edu.monster.BuildConfig.FED_API,ticketUrl:String=ec.edu.monster.BuildConfig.TICKET_API) { val api=ApiService(fedUrl,ticketUrl);val worker=Executors.newSingleThreadExecutor();val matches=mutableStateListOf<Partido>();val seats=mutableStateListOf<Asiento>();val chosen=mutableStateListOf<Asiento>();val purchases=mutableStateListOf<String>();val notice=mutableStateOf("");val busy=mutableStateOf(false);val user=mutableStateOf("");val admin=mutableStateOf(false);val match=mutableStateOf<Partido?>(null);val locations=mutableStateListOf<JSONObject>()
 fun configureEndpoints(fedUrl:String,ticketUrl:String){api.fed=fedUrl.trimEnd('/');api.ticket=ticketUrl.trimEnd('/')}
 fun task(block:()->Unit){busy.value=true;worker.execute{try{block()}catch(e:Exception){notice.value=e.message?:"Error de conexión"}finally{busy.value=false}}}
 fun loadMatches(all:Boolean=false){task{val data=api.matches(all);matches.clear();matches.addAll(data);notice.value="${data.size} partidos cargados"}}
 fun open(m:Partido){match.value=m;chosen.clear();task{val all=api.seats(m.codigo);seats.clear();seats.addAll(all);notice.value="Asientos disponibles y ocupados cargados"}}
 fun login(u:String,p:String){if(u.equals("MONSTER",true)&&p=="MONSTER9"){user.value="ADMIN";admin.value=true;loadMatches(true)}else{user.value=u.trim();admin.value=false;notice.value="Sesión local iniciada. El servicio no publica un endpoint de autenticación."}}
 fun buy(cedula:String,method:String,term:Int){task{val f=api.invoice(cedula,method,chosen.map{it.codigo},term);notice.value="Factura ${f.optString("numero")} · subtotal $${f.optString("subtotal")} · descuento $${f.optString("descuento")} · IVA $${f.optString("iva")} · TOTAL $${f.optString("total")}";chosen.clear();user.value=cedula;loadPurchases(cedula)}}
 fun loadPurchases(id:String){task{val a=api.purchases(id);purchases.clear();for(i in 0 until a.length())purchases.add(a.getJSONObject(i).toString(2));notice.value="${a.length()} compras encontradas"}}
 fun save(code:String,home:String,away:String,date:String,stadium:String,existing:Boolean){task{val data=JSONObject().put("codigo",code).put("equipoLocal",home).put("equipoVisitante",away).put("fechaHora",date).put("estadioCodigo",stadium);api.saveMatch(data,if(existing)code else null);notice.value="Partido guardado";loadMatches(true)}}
 fun delete(code:String){task{api.deleteMatch(code);notice.value="Partido eliminado";loadMatches(true)}}
}
