package ec.edu.monster.servicios
import ec.edu.monster.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class ApiService(var fed:String=BuildConfig.FED_API,var ticket:String=BuildConfig.TICKET_API){
 fun call(base:String,path:String,method:String="GET",body:JSONObject?=null):String{val c=URL(base+path).openConnection() as HttpURLConnection;c.requestMethod=method;c.connectTimeout=8000;c.readTimeout=15000;c.setRequestProperty("Content-Type","application/json");if(body!=null){c.doOutput=true;c.outputStream.use{it.write(body.toString().toByteArray())}};val code=c.responseCode;val stream=if(code in 200..299)c.inputStream else c.errorStream;val text=stream?.bufferedReader()?.use{it.readText()}?:"";c.disconnect();if(code !in 200..299)error("HTTP $code: $text");return text}
 fun matches(all:Boolean=false)=JSONArray(call(if(all)ticket else fed,if(all)"/partidos/todos" else "/partidos")).let{a->(0 until a.length()).map{val x=a.getJSONObject(it);ec.edu.monster.modelos.Partido(x.optString("codigo"),x.optString("equipoLocal"),x.optString("equipoVisitante"),x.optString("fechaHora"),x.optString("estadioCodigo"))}}
 fun locations(code:String)=JSONArray(call(fed,"/partidos/${enc(code)}/localidades")).let{a->(0 until a.length()).map{a.getJSONObject(it)}}
 fun seats(code:String)=JSONArray(call(ticket,"/partidos/${enc(code)}/asientos")).let{a->(0 until a.length()).map{val x=a.getJSONObject(it);ec.edu.monster.modelos.Asiento(x.optString("codigo"),x.optString("fila"),x.optString("numero"),x.optString("estado"),x.optString("localidad"),x.optDouble("precioBase"))}}
 fun purchases(cedula:String)=JSONArray(call(ticket,if(cedula=="ADMIN")"/facturas" else "/facturas?cliente=${enc(cedula)}"))
 fun invoice(cedula:String,method:String,ids:List<String>,term:Int)=JSONObject().put("clienteCedula",cedula).put("metodoPago",method).put("asientos",JSONArray(ids)).put("plazoMeses",term).let{JSONObject(call(ticket,"/facturas","POST",it))}
 fun saveMatch(m:JSONObject,code:String?=null)=call(ticket,"/partidos"+(code?.let{"/${enc(it)}"}?:""),if(code==null)"POST" else "PUT",m)
 fun deleteMatch(code:String)=call(ticket,"/partidos/${enc(code)}","DELETE")
 private fun enc(s:String)=URLEncoder.encode(s,"UTF-8")
}
