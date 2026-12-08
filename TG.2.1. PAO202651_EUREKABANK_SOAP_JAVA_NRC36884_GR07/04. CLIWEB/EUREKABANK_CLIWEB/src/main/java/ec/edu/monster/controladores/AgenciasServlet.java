package ec.edu.monster.controladores;
import ec.edu.monster.servicios.ClienteSoapEureka;
import jakarta.servlet.*;import jakarta.servlet.annotation.WebServlet;import jakarta.servlet.http.*;import java.io.IOException;
@WebServlet(urlPatterns={"/agencias","/agencias/datos"})
public class AgenciasServlet extends HttpServlet {
 @Override protected void doGet(HttpServletRequest req,HttpServletResponse res)throws ServletException,IOException{
  res.setCharacterEncoding("UTF-8");res.setHeader("X-Content-Type-Options","nosniff");
  if(!"/agencias/datos".equals(req.getServletPath())){req.getRequestDispatcher("/WEB-INF/agencias.jsp").forward(req,res);return;}
  res.setContentType("application/json");res.setHeader("Cache-Control","no-store");
  try{res.getWriter().write(new ClienteSoapEureka().agencias().toString());}catch(Exception ex){getServletContext().log("Error al consultar agencias SOAP",ex);res.setStatus(502);res.getWriter().write("{\"mensaje\":\"No se pudieron cargar las agencias. Intenta nuevamente.\"}");}
 }
}
