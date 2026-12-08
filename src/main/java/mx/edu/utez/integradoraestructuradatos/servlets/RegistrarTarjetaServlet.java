package mx.edu.utez.integradoraestructuradatos.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import mx.edu.utez.integradoraestructuradatos.repository.RepositorioTarjeta;
import java.io.IOException;

@WebServlet(name="RegistrarTarjetaServlet",urlPatterns={"/registrarTarjeta"})
public class RegistrarTarjetaServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response) throws ServletException,IOException {
        String numero=request.getParameter("numeroBinario"); if(numero!=null) numero=numero.trim();
        if(!RepositorioTarjeta.esBinarioValido(numero)) { request.setAttribute("mensajeError","El número debe contener exactamente 8 dígitos binarios (0 y 1)."); request.getRequestDispatcher("/NuevaTarjeta.jsp").forward(request,response); return; }
        try {
            if(RepositorioTarjeta.existeTarjeta(numero)) { request.setAttribute("mensajeError","La tarjeta ya está registrada."); request.getRequestDispatcher("/NuevaTarjeta.jsp").forward(request,response); return; }
            RepositorioTarjeta.registrar(numero); request.setAttribute("mensajeExito","Tarjeta registrada correctamente."); request.getRequestDispatcher("/NuevaTarjeta.jsp").forward(request,response);
        } catch(Exception e) { throw new ServletException("No se pudo registrar la tarjeta.",e); }
    }
}
