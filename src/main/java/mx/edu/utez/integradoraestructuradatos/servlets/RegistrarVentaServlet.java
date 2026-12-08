package mx.edu.utez.integradoraestructuradatos.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import mx.edu.utez.integradoraestructuradatos.repository.*;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.tda.Paquete;
import java.io.IOException;
import java.time.LocalDate;

@WebServlet("/RegistrarVentaServlet")
public class RegistrarVentaServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response) throws ServletException,IOException {
        request.setCharacterEncoding("UTF-8");
        String tarjeta=limpiar(request.getParameter("tarjeta")); String cliente=limpiar(request.getParameter("nombreCliente"));
        String placas=limpiar(request.getParameter("matriculas")).toUpperCase(); String nombrePaquete=limpiar(request.getParameter("paquete"));
        if(tarjeta.isEmpty()||cliente.isEmpty()||placas.isEmpty()||nombrePaquete.isEmpty()) { response.sendRedirect(request.getContextPath()+"/PantallaPrincipal.jsp?error=vacios"); return; }
        if(!RepositorioTarjeta.esBinarioValido(tarjeta)) { response.sendRedirect(request.getContextPath()+"/PantallaPrincipal.jsp?error=binario"); return; }
        if(cliente.length()>100 || !cliente.matches("[\\p{L}\\p{M} .'-]{2,100}")) { response.sendRedirect(request.getContextPath()+"/PantallaPrincipal.jsp?error=cliente"); return; }
        if(!placas.matches("[A-Z0-9-]{5,15}")) { response.sendRedirect(request.getContextPath()+"/PantallaPrincipal.jsp?error=placas"); return; }
        Paquete paquete=RepositorioPaquetes.buscar(nombrePaquete);
        if(paquete==null) { response.sendRedirect(request.getContextPath()+"/PantallaPrincipal.jsp?error=paquete"); return; }
        try {
            if(!RepositorioTarjeta.existeTarjeta(tarjeta)) RepositorioTarjeta.registrar(tarjeta);
            String empleado=(String)request.getSession().getAttribute("usuarioLogueado");
            RepositorioServicios.registrar(tarjeta,cliente,empleado,placas,paquete.nombre,paquete.precio,LocalDate.now());
            response.sendRedirect(request.getContextPath()+"/PantallaPrincipal.jsp?exito=1&tarjeta="+tarjeta);
        } catch(Exception e) { throw new ServletException("No se pudo registrar el servicio en MySQL.",e); }
    }
    private String limpiar(String s) { return s==null?"":s.trim(); }
}
