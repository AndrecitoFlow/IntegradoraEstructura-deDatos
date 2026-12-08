package mx.edu.utez.integradoraestructuradatos.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import mx.edu.utez.integradoraestructuradatos.repository.*;

@WebListener
public class InicializadorAplicacion implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            RepositorioUsuarios.inicializar();
            RepositorioPaquetes.inicializar();
            RepositorioTarjeta.inicializar();
            RepositorioServicios.inicializar();
            event.getServletContext().log("Car Wash: conexión MySQL e información inicial cargadas correctamente.");
        } catch (Exception e) {
            event.getServletContext().log("ERROR al iniciar Car Wash. Revisa MySQL y el script database.sql.", e);
            throw new IllegalStateException("No se pudo inicializar la aplicación porque MySQL no está disponible.", e);
        }
    }
}
