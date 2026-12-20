package ec.edu.monster.controladores;
import jakarta.faces.application.FacesMessage;import jakarta.faces.context.FacesContext;
public final class Avisos{public static void ok(String s){FacesContext.getCurrentInstance().addMessage(null,new FacesMessage(FacesMessage.SEVERITY_INFO,s,null));}public static void error(Exception e){FacesContext.getCurrentInstance().addMessage(null,new FacesMessage(FacesMessage.SEVERITY_ERROR,e.getMessage(),null));}public static String json(Object value){return ec.edu.monster.servicios.ClienteRestTicket.JSON.toJson(value).replace("<","\\u003c").replace(">","\\u003e").replace("&","\\u0026");}private Avisos(){}}

