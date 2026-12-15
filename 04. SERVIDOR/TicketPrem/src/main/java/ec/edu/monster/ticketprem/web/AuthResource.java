package ec.edu.monster.ticketprem.web;

import ec.edu.monster.ticketprem.config.PasswordService;
import ec.edu.monster.ticketprem.config.TxService;
import ec.edu.monster.ticketprem.dao.ClienteDao;
import ec.edu.monster.ticketprem.model.Cliente;
import ec.edu.monster.ticketprem.web.dto.AuthResponse;
import ec.edu.monster.ticketprem.web.dto.LoginRequest;
import ec.edu.monster.ticketprem.web.dto.RegistroRequest;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Consumes(MediaType.APPLICATION_JSON)
public class AuthResource {
    private static final String SESSION_USER = "ticketprem.user";
    private static final String SESSION_ROLE = "ticketprem.role";
    private static final String ADMIN_PASSWORD = "MONSTER9";

    @Inject ClienteDao clienteDao;
    @Inject PasswordService passwordService;
    @Inject TxService tx;
    @Context HttpServletRequest request;

    @POST
    @Path("/registro")
    public Response register(RegistroRequest data) {
        if (data == null || blank(data.cedula()) || blank(data.nombre()) || blank(data.apellido())
                || data.fechaNacimiento() == null || data.password() == null || data.password().length() < 8) {
            return Response.status(400).entity("Completa los datos y usa una contraseña de al menos 8 caracteres.").build();
        }
        if ("MONSTER".equalsIgnoreCase(data.cedula().trim())) {
            return Response.status(409).entity("Esta cédula está reservada.").build();
        }
        String cedula = data.cedula().trim();
        if (clienteDao.findById(cedula).isPresent()) {
            return Response.status(409).entity("Ya existe una cuenta con esa cédula.").build();
        }
        Cliente cliente = new Cliente();
        cliente.setCedula(cedula);
        cliente.setNombre(data.nombre().trim());
        cliente.setApellido(data.apellido().trim());
        cliente.setFechaNacimiento(data.fechaNacimiento().atStartOfDay());
        cliente.setGenero(data.genero());
        cliente.setTelefono(data.telefono());
        cliente.setEmail(data.email());
        cliente.setPasswordHash(passwordService.hash(data.password()));
        cliente.setRol("CLIENTE");
        tx.inTransaction(() -> clienteDao.save(cliente));
        loginSession(cedula, "CLIENTE");
        return Response.status(201).entity(new AuthResponse(cedula, cliente.getNombre(), "CLIENTE")).build();
    }

    @POST
    @Path("/login")
    public Response login(LoginRequest data) {
        if (data == null || blank(data.usuario()) || data.password() == null) {
            return Response.status(400).entity("Ingresa usuario y contraseña.").build();
        }
        String username = data.usuario().trim();
        if ("MONSTER".equalsIgnoreCase(username) && ADMIN_PASSWORD.equals(data.password())) {
            loginSession("MONSTER", "ADMIN");
            return Response.ok(new AuthResponse("MONSTER", "Monster Admin", "ADMIN")).build();
        }
        Cliente cliente = clienteDao.findById(username).orElse(null);
        if (cliente == null || !passwordService.matches(data.password(), cliente.getPasswordHash())) {
            return Response.status(401).entity("Cédula o contraseña incorrectos.").build();
        }
        loginSession(cliente.getCedula(), "CLIENTE");
        return Response.ok(new AuthResponse(cliente.getCedula(), cliente.getNombre(), "CLIENTE")).build();
    }

    @POST
    @Path("/logout")
    public Response logout() {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        return Response.noContent().build();
    }

    @jakarta.ws.rs.GET
    @Path("/sesion")
    @jakarta.ws.rs.Produces(MediaType.APPLICATION_JSON)
    public Response currentSession() {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SESSION_USER) == null) {
            return Response.status(401).entity("No hay una sesión activa.").build();
        }
        String cedula = (String) session.getAttribute(SESSION_USER);
        String role = (String) session.getAttribute(SESSION_ROLE);
        if ("ADMIN".equals(role)) return Response.ok(new AuthResponse(cedula, "Monster Admin", role)).build();
        Cliente cliente = clienteDao.findById(cedula).orElse(null);
        if (cliente == null) return Response.status(401).entity("La cuenta ya no existe.").build();
        return Response.ok(new AuthResponse(cedula, cliente.getNombre(), role)).build();
    }

    private void loginSession(String cedula, String role) {
        HttpSession old = request.getSession(false);
        if (old != null) old.invalidate();
        HttpSession session = request.getSession(true);
        session.setAttribute(SESSION_USER, cedula);
        session.setAttribute(SESSION_ROLE, role);
        session.setMaxInactiveInterval(8 * 60 * 60);
    }

    private boolean blank(String text) { return text == null || text.isBlank(); }

    public static String user(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (String) session.getAttribute(SESSION_USER);
    }

    public static boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && "ADMIN".equals(session.getAttribute(SESSION_ROLE));
    }
}
