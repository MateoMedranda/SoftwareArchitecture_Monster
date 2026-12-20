package ec.edu.monster.controladores;
import jakarta.inject.Named;import jakarta.enterprise.context.SessionScoped;import java.io.Serializable;
@Named("sesionBean")@SessionScoped public class SesionBean implements Serializable {
 private final TicketControlador app=new TicketControlador();private String usuario="",password="",retorno="";
 public TicketControlador getApp(){return app;}public boolean isAutenticado(){return app.isAutenticado();}public boolean isAdmin(){return app.isAdmin();}public String getNombre(){return app.getNombre();}public int getCantidad(){return app.getCarrito().size();}
 public String getUsuario(){return usuario;}public void setUsuario(String v){usuario=v;}public String getPassword(){return password;}public void setPassword(String v){password=v;}public void retorno(String v){retorno=v;}
 public String ingresar(){try{app.ingresar(usuario,password);password="";String next=retorno.isBlank()?"partidos.xhtml":retorno;retorno="";return next+(next.contains("?")?"&":"?")+"faces-redirect=true";}catch(Exception e){password="";Avisos.error(e);return null;}}
 public String salir(){try{app.salir();}catch(Exception e){Avisos.error(e);}return "login?faces-redirect=true";}
}

