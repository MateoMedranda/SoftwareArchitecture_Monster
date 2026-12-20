package ec.edu.monster.vistas;
import ec.edu.monster.modelos.Modelos;import java.io.*;import java.util.*;import java.nio.charset.StandardCharsets;
public class ConsolaVista {
 private final BufferedReader input=new BufferedReader(new InputStreamReader(System.in,StandardCharsets.UTF_8));
 public void titulo(String t){System.out.println("\n============================================================\n  "+t+"\n============================================================");}
 public String leer(String t){System.out.print(t+": ");try{String s=input.readLine();if(s==null)throw new FinEntrada();return s.trim();}catch(IOException e){throw new FinEntrada();}}
 public String clave(){if(System.console()!=null){char[] value=System.console().readPassword("Contraseña: ");if(value==null)throw new FinEntrada();return new String(value);}return leer("Contraseña");}
 public int numero(String t,int min,int max,int def){while(true){String s=leer(t+(def>=min&&def<=max?" ["+def+"]":""));if(s.isEmpty()&&def>=min&&def<=max)return def;try{int n=Integer.parseInt(s);if(n>=min&&n<=max)return n;}catch(NumberFormatException ignored){}mensaje("Escribe un número entre "+min+" y "+max);}}
 public boolean confirmar(String t,boolean def){while(true){String s=leer(t+(def?" [S/n]":" [s/N]"));if(s.isEmpty())return def;if(Set.of("s","si","sí").contains(s.toLowerCase(Locale.ROOT)))return true;if(Set.of("n","no").contains(s.toLowerCase(Locale.ROOT)))return false;mensaje("Responde S o N.");}}
 public Map<String,Object> elegir(String titulo,List<Map<String,Object>> opciones,java.util.function.Function<Map<String,Object>,String> texto){if(opciones.isEmpty()){mensaje("No hay opciones disponibles.");return null;}int page=0;while(true){titulo(titulo);int start=page*10,end=Math.min(start+10,opciones.size());for(int i=start;i<end;i++)System.out.println((i+1)+". "+texto.apply(opciones.get(i)));System.out.println("N Siguiente · A Anterior · 0 Volver");String s=leer("Opción");if(s.equals("0"))return null;if(s.equalsIgnoreCase("n")&&end<opciones.size()){page++;continue;}if(s.equalsIgnoreCase("a")&&page>0){page--;continue;}try{int n=Integer.parseInt(s);if(n>start&&n<=end)return opciones.get(n-1);}catch(NumberFormatException ignored){}mensaje("Elige un número mostrado.");}}
 public void mensaje(String t){System.out.println(t);}
 public String partido(Map<String,Object> p){return Modelos.s(p,"EquipoLocal")+" vs "+Modelos.s(p,"EquipoVisitante")+" · "+Modelos.fecha(Modelos.s(p,"FechaHora"))+" · "+Modelos.s(p,"Estadio");}
 public String entrada(Map<String,Object> i){return Modelos.s(i,"Partido")+" · "+Modelos.s(i,"Localidad")+" · Fila "+Modelos.s(i,"Fila")+", asiento "+Modelos.s(i,"Numero")+" · "+Modelos.s(i,"Ocupante")+" · "+Modelos.dinero(Modelos.n(i,"Precio"));}
 public void carrito(List<Map<String,Object>> items){titulo("MI CARRITO");if(items.isEmpty())mensaje("Tu carrito está vacío.");for(int i=0;i<items.size();i++)mensaje((i+1)+". "+entrada(items.get(i)));}
 public static class FinEntrada extends RuntimeException{}
}

