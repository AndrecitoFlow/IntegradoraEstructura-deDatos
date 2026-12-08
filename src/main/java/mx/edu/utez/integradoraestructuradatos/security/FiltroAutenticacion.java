package mx.edu.utez.integradoraestructuradatos.security;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Set;

@WebFilter("/*")
public class FiltroAutenticacion implements Filter {
    private static final Set<String> PUBLICOS = Set.of("/index.jsp", "/LoginServlet", "/favicon.ico");
    private static final Set<String> SOLO_ADMIN = Set.of(
            "/GestionPaquetes.jsp", "/EdicionPaquetes.jsp", "/PaqueteServlet",
            "/NuevaTarjeta.jsp", "/registrarTarjeta", "/paquetes.jsp");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getRequestURI().substring(request.getContextPath().length());

        response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        response.setDateHeader("Expires", 0);

        if (PUBLICOS.contains(path) || path.startsWith("/css/") || path.startsWith("/assets/")) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        String usuario = session == null ? null : (String) session.getAttribute("usuarioLogueado");
        String rol = session == null ? null : (String) session.getAttribute("rol");

        if (usuario == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp?error=sesion");
            return;
        }
        if (SOLO_ADMIN.contains(path) && !"ADMINISTRADOR".equals(rol)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "No tienes permisos para realizar esta operación.");
            return;
        }
        chain.doFilter(req, res);
    }
}
