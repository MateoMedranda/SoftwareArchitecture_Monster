package ec.edu.monster.servicios;
import ec.edu.monster.configuracion.ConfiguracionSoap;
import org.json.*;import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.*;import java.net.*;import java.nio.charset.StandardCharsets;import java.util.*;
/** HTTP/XML nativo. Rechaza DTD y nunca reenvía credenciales en redirecciones. */
final class SoapTransport {
 private static final String NS="http://servicios.monster.edu.ec/";
 static String escape(String s){return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&apos;");}
 static String params(JSONObject p)throws JSONException{StringBuilder b=new StringBuilder();Iterator<String> keys=p.keys();while(keys.hasNext()){String k=keys.next();if(!k.matches("[a-zA-Z][a-zA-Z0-9]*"))throw new IllegalArgumentException("Campo XML inválido");Object value=p.get(k);if(value!=JSONObject.NULL)b.append('<').append(k).append('>').append(escape(String.valueOf(value))).append("</").append(k).append('>');}return b.toString();}
 static Object request(String service,String op,String token,String body,String result,boolean list)throws Exception{
  String header=token==null?"":"<s:token>"+escape(token)+"</s:token>";
  String xml="<?xml version=\"1.0\" encoding=\"UTF-8\"?><soap:Envelope xmlns:soap=\"http://schemas.xmlsoap.org/soap/envelope/\" xmlns:s=\""+NS+"\"><soap:Header>"+header+"</soap:Header><soap:Body><s:"+op+">"+body+"</s:"+op+"></soap:Body></soap:Envelope>";
  HttpURLConnection c=(HttpURLConnection)new URL(ConfiguracionSoap.baseUrl()+"/"+service).openConnection();
  try {c.setRequestMethod("POST");c.setInstanceFollowRedirects(false);c.setConnectTimeout(8000);c.setReadTimeout(30000);c.setDoOutput(true);c.setRequestProperty("Content-Type","text/xml; charset=UTF-8");c.setRequestProperty("SOAPAction","\"\"");try(OutputStream out=c.getOutputStream()){out.write(xml.getBytes(StandardCharsets.UTF_8));}
   int status=c.getResponseCode();if(status>=300&&status<400)throw new IOException("El servidor SOAP redirigió la solicitud.");InputStream stream=status>=400?c.getErrorStream():c.getInputStream();if(stream==null)throw new IOException("SOAP HTTP "+status);
   Document document;try(InputStream in=stream){document=parse(in);}
   NodeList faults=document.getElementsByTagNameNS("*","faultstring");if(faults.getLength()>0)throw new IllegalStateException(faults.item(0).getTextContent());if(status>=400)throw new IOException("SOAP HTTP "+status);
   NodeList nodes=document.getElementsByTagNameNS("*",result);if(list){JSONArray a=new JSONArray();for(int i=0;i<nodes.getLength();i++)a.put(object((Element)nodes.item(i)));return a;}
   if(nodes.getLength()==0)throw new IOException("Respuesta SOAP sin el elemento "+result);Element element=(Element)nodes.item(0);return object(element);
  }finally{c.disconnect();}
 }
 private static Document parse(InputStream input)throws Exception{
  org.xmlpull.v1.XmlPullParser parser=android.util.Xml.newPullParser();parser.setFeature(org.xmlpull.v1.XmlPullParser.FEATURE_PROCESS_DOCDECL,false);parser.setInput(input,"UTF-8");
  Document document=DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();Deque<Element> stack=new ArrayDeque<>();int count=0;
  for(int event=parser.getEventType();event!=org.xmlpull.v1.XmlPullParser.END_DOCUMENT;event=parser.nextToken()){
   if(event==org.xmlpull.v1.XmlPullParser.DOCDECL)throw new IOException("No se permiten declaraciones DTD en SOAP.");
   if(event==org.xmlpull.v1.XmlPullParser.START_TAG){if(++count>50000||stack.size()>64)throw new IOException("Respuesta SOAP demasiado grande.");Element element=document.createElementNS(parser.getNamespace(),parser.getName());if(stack.isEmpty())document.appendChild(element);else stack.peek().appendChild(element);stack.push(element);}
   else if(event==org.xmlpull.v1.XmlPullParser.END_TAG)stack.pop();
   else if(event==org.xmlpull.v1.XmlPullParser.TEXT||event==org.xmlpull.v1.XmlPullParser.CDSECT||event==org.xmlpull.v1.XmlPullParser.ENTITY_REF){String text=parser.getText();if(text==null)throw new IOException("Entidad XML no permitida.");if(!stack.isEmpty())stack.peek().appendChild(document.createTextNode(text));}
  }return document;
 }
 private static JSONObject object(Element element)throws JSONException{JSONObject out=new JSONObject();for(Node node=element.getFirstChild();node!=null;node=node.getNextSibling()){if(!(node instanceof Element))continue;Element e=(Element)node;boolean nested=false;for(Node child=e.getFirstChild();child!=null;child=child.getNextSibling())if(child instanceof Element){nested=true;break;}Object value=nested?object(e):e.getTextContent();String k=e.getLocalName();if(out.has(k)){Object old=out.get(k);if(old instanceof JSONArray)((JSONArray)old).put(value);else out.put(k,new JSONArray().put(old).put(value));}else out.put(k,value);}return out;}
 static Object banca(String method,String route,String token,String body)throws Exception{
  JSONObject p=body==null?new JSONObject():new JSONObject(body);String service,op,result;boolean list=false;
  if(route.equals("/auth/login")){service="LoginServicio/LoginControlador";op="login";result="respuestaLogin";}
  else if(route.startsWith("/cuentas")){service="CuentaServicio/CuentaControlador";
   if(route.equals("/cuentas/disponibilidades")){op="listarDisponibilidades";result="disponibilidad";list=true;}
   else if(route.equals("/cuentas/clientes")){op="listarClientesParaCuenta";result="cliente";list=true;}
   else if(route.startsWith("/cuentas/para-usuario/")){op="crearCuentaParaUsuario";result="cuenta";p.put("usuarioId",decode(route.substring(22)));}
   else{op="listarCuentas";result="return";list=true;}
  }else if(route.startsWith("/usuarios/")){service="UsuarioServicio/UsuarioControlador";op="obtenerPerfilBancario";result="perfil";p.put("usuarioId",decode(route.split("/")[2]));}
  else if(route.startsWith("/transacciones")){service="TransaccionServicio/TransaccionControlador";
   if(route.contains("?cuentaId=")){op="listarPorCuenta";result="transacciones";list=true;p.put("cuentaId",decode(route.substring(route.indexOf("=")+1)));}
   else if(route.endsWith("/transferencias")){op="realizarTransferencia";result="respuesta";}
   else if(route.endsWith("/movimientos")){op="generarTransaccion";result="respuesta";}
   else{op="reversarTransaccion";result="respuesta";p.put("transaccionId",decode(route.split("/")[2]));}
  }else throw new IllegalArgumentException("Operación bancaria no soportada por SOAP");
  // Las operaciones sin DTO devuelven un escalar; solo se necesita comprobar el Fault.
  if(result.equals("respuesta"))return request(service,op,token,params(p),op+"Response",false);
  Object data=request(service,op,token,params(p),result,list);if(op.equals("obtenerPerfilBancario")){JSONObject x=(JSONObject)data;Object accounts=x.opt("cuentas");if(accounts instanceof JSONObject)x.put("cuentas",new JSONArray().put(accounts));else if(accounts==null)x.put("cuentas",new JSONArray());}return data;
 }
 private static String decode(String s)throws Exception{return URLDecoder.decode(s,"UTF-8");}
}
