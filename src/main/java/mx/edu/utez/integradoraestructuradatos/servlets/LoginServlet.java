package mx.edu.utez.integradoraestructuradatos.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import mx.edu.utez.integradoraestructuradatos.repository.RepositorioUsuarios;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.tda.Usuario;
import java.io.IOException;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response) throws ServletException,IOException {
        request.setCharacterEncoding("UTF-8");
        String usuario=request.getParameter("usuario"); String password=request.getParameter("password");
        if(usuario==null || usuario.trim().isEmpty() || password==null || password.isEmpty()) { response.sendRedirect(request.getContextPath()+"/index.jsp?error=vacios"); return; }
        try {
            Usuario autenticado=RepositorioUsuarios.autenticar(usuario.trim(),password);
            if(autenticado==null) { response.sendRedirect(request.getContextPath()+"/index.jsp?error=credenciales"); return; }
            HttpSession anterior=request.getSession(false); if(anterior!=null) anterior.invalidate();
            HttpSession session=request.getSession(true); request.changeSessionId();
            session.setAttribute("usuarioLogueado",autenticado.usuario); session.setAttribute("rol",autenticado.rol);
            session.setMaxInactiveInterval(30*60);
            response.sendRedirect(request.getContextPath()+"/PantallaInicio.jsp");
        } catch(Exception e) { throw new ServletException("No se pudo validar el acceso. Verifica la conexión con MySQL.",e); }
    }
}
