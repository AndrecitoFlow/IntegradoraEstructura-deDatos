package mx.edu.utez.integradoraestructuradatos.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import mx.edu.utez.integradoraestructuradatos.repository.RepositorioPaquetes;
import java.io.IOException;

@WebServlet("/PaqueteServlet")
public class PaqueteServlet extends HttpServlet {
    @Override protected void doPost(HttpServletRequest request,HttpServletResponse response) throws ServletException,IOException {
        request.setCharacterEncoding("UTF-8");
        String accion=request.getParameter("accion"); String nombre=request.getParameter("nombre");
        String descripcion=request.getParameter("descripcion"); String precioTexto=request.getParameter("precio"); String duracionTexto=request.getParameter("duracion");
        try {
            if("eliminar".equals(accion)) {
                if(nombre==null || nombre.trim().isEmpty()) throw new IllegalArgumentException("Selecciona un paquete.");
                RepositorioPaquetes.eliminar(nombre.trim());
            } else if("crear".equals(accion) || "editar".equals(accion)) {
                nombre=limpiar(nombre); descripcion=limpiar(descripcion);
                if(!nombre.matches("[\\p{L}\\p{M}0-9 ._-]{3,80}")) throw new IllegalArgumentException("El nombre debe tener entre 3 y 80 caracteres y solo usar letras, números, espacios, puntos, guiones o guion bajo.");
                if(descripcion.isEmpty() || descripcion.length()>500 || descripcion.contains("<") || descripcion.contains(">")) throw new IllegalArgumentException("La descripción es obligatoria, no debe superar 500 caracteres ni contener etiquetas HTML.");
                double precio=Double.parseDouble(precioTexto); int duracion=Integer.parseInt(duracionTexto);
                if(!Double.isFinite(precio) || precio<=0 || precio>100000) throw new IllegalArgumentException("El precio debe ser mayor que cero.");
                if(duracion<=0 || duracion>1440) throw new IllegalArgumentException("La duración debe estar entre 1 y 1440 minutos.");
                if("crear".equals(accion)) {
                    if(RepositorioPaquetes.existePaquete(nombre)) throw new IllegalArgumentException("Ya existe un paquete con ese nombre.");
                    RepositorioPaquetes.registrar(nombre,descripcion,precio,duracion);
                } else {
                    String original=limpiar(request.getParameter("nombreOriginal"));
                    if(!original.equalsIgnoreCase(nombre) && RepositorioPaquetes.existePaquete(nombre)) throw new IllegalArgumentException("El nuevo nombre ya está registrado.");
                    if(!RepositorioPaquetes.actualizar(original,nombre,descripcion,precio,duracion)) throw new IllegalArgumentException("No se encontró el paquete.");
                }
            } else throw new IllegalArgumentException("Acción no válida.");
            response.sendRedirect(request.getContextPath()+"/GestionPaquetes.jsp?resultado=ok");
        } catch(NumberFormatException e) { response.sendRedirect(request.getContextPath()+"/GestionPaquetes.jsp?error=numero"); }
          catch(IllegalArgumentException e) { response.sendRedirect(request.getContextPath()+"/GestionPaquetes.jsp?error=validacion"); }
          catch(Exception e) { throw new ServletException("No fue posible guardar el paquete.",e); }
    }
    private String limpiar(String valor) { return valor==null?"":valor.trim(); }
}
