package ec.edu.monster.controladores;

import ec.edu.monster.servicios.ClienteSoapEureka;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.*;
import java.io.Serializable;
import java.util.*;

@Named @ViewScoped
public class ComerciosBean implements Serializable {
    private static final long serialVersionUID=1L;
    @Inject private SesionBean sesion;
    private List<Map<String,String>> comercios=new ArrayList<>(), codigos=new ArrayList<>();
    private Map<String,String> formulario=new LinkedHashMap<>();
    private String establecimientoId, mensaje, imagen, contenido;
    public String validarAcceso(){return sesion.getActiva() && sesion.getAdministrador()?null:"/panel.xhtml?faces-redirect=true";}
    public void cargar(){try{comercios=new ClienteSoapEureka().gestionQr("listarEstablecimientos",sesion.getToken(),Map.of());}catch(Exception e){error(e);}}
    public void registrar(){try{var cliente=new ClienteSoapEureka();cliente.gestionQr("registrarEstablecimiento",sesion.getToken(),formulario);formulario=new LinkedHashMap<>();cargar();mensaje="Comercio registrado correctamente.";}catch(Exception e){error(e);}}
    public void generar(){try{var cliente=new ClienteSoapEureka();var result=cliente.gestionQr("generarQR",sesion.getToken(),Map.of("establecimientoId",establecimientoId));mostrar(result.get(0));listarCodigos();mensaje="Código QR generado con vigencia de 30 días.";}catch(Exception e){error(e);}}
    public void listarCodigos(){try{codigos=new ClienteSoapEureka().gestionQr("listarCodigosQR",sesion.getToken(),Map.of("establecimientoId",establecimientoId));}catch(Exception e){error(e);}}
    public void verCodigo(String id){for(var codigo:codigos)if(id.equals(codigo.get("qrId"))){try{mostrar(codigo);}catch(Exception e){error(e);}return;}}
    private void mostrar(Map<String,String> codigo)throws Exception{imagen=new ClienteSoapEureka().imagenQr(sesion.getToken(),codigo.get("qrId"));contenido=codigo.getOrDefault("contenido","EUREKABANK|PAY|"+codigo.get("qrToken"));}
    private void error(Exception e){mensaje=e.getMessage()==null?"No se pudo completar la operación.":e.getMessage();}
    public List<Map<String,String>> getComercios(){return comercios;}public List<Map<String,String>> getCodigos(){return codigos;}
    public Map<String,String> getFormulario(){return formulario;}public String getMensaje(){return mensaje;}
    public String getEstablecimientoId(){return establecimientoId;}public void setEstablecimientoId(String value){establecimientoId=value;}
    public String getImagen(){return imagen;}public String getContenido(){return contenido;}
}
