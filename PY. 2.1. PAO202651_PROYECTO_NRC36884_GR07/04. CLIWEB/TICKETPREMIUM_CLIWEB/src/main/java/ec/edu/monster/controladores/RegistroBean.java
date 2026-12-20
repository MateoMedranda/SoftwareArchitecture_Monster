package ec.edu.monster.controladores;
import jakarta.inject.*;import jakarta.faces.view.ViewScoped;import java.io.Serializable;import java.util.*;
@Named("registroBean")@ViewScoped public class RegistroBean implements Serializable {
 @Inject private SesionBean sesion;private final Map<String,Object> datos=new LinkedHashMap<>(Map.of("Cedula","","Nombre","","Apellido","","FechaNacimiento","1990-01-01","Genero","MASCULINO","Email","","Password",""));
 public Map<String,Object> getDatos(){return datos;}
 public String registrar(){try{String user=sesion.getApp().registrar(datos);sesion.setUsuario(user);Avisos.ok("Cuenta creada. Su usuario es "+user+".");jakarta.faces.context.FacesContext.getCurrentInstance().getExternalContext().getFlash().setKeepMessages(true);return "login?faces-redirect=true";}catch(Exception e){Avisos.error(e);return null;}}
}

