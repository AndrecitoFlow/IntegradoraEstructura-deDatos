package mx.edu.utez.integradoraestructuradatos.repository;

import mx.edu.utez.integradoraestructuradatos.config.ConexionBD;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.PilaServicio;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.tda.Servicio;
import java.sql.*;
import java.time.LocalDate;

public class RepositorioServicios {
    private static PilaServicio historial = new PilaServicio();
    public static synchronized void inicializar() throws SQLException {
        historial = new PilaServicio();
        try(Connection cn=ConexionBD.obtenerConexion(); Statement st=cn.createStatement(); ResultSet rs=st.executeQuery("SELECT numero_tarjeta,nombre_cliente,nombre_empleado,matriculas,paquete,precio,fecha FROM servicios ORDER BY id ASC")) {
            while(rs.next()) historial.apilar(new Servicio(rs.getString("numero_tarjeta"),rs.getString("nombre_cliente"),rs.getString("nombre_empleado"),rs.getString("matriculas"),rs.getString("paquete"),rs.getDouble("precio"),rs.getDate("fecha").toLocalDate()));
        }
        if (historial.estaVacia()) {
            registrar("00000001", "Carlos Perez", "vendedor", "PXA-123-A", "Lavado Basico", 120.0, LocalDate.of(2026, 11, 20));
            registrar("00000010", "Ana Gomez", "vendedor", "RTM-894-B", "Lavado Completo", 200.0, LocalDate.of(2026, 11, 21));
            registrar("00000001", "Carlos Perez", "vendedor", "PXA-123-A", "Encerado Premium", 350.0, LocalDate.of(2026, 11, 21));
        }
    }
    public static synchronized void registrar(String tarjeta,String cliente,String empleado,String matriculas,String paquete,double precio,LocalDate fecha) throws SQLException {
        try(Connection cn=ConexionBD.obtenerConexion(); PreparedStatement ps=cn.prepareStatement("INSERT INTO servicios(numero_tarjeta,nombre_cliente,nombre_empleado,matriculas,paquete,precio,fecha) VALUES(?,?,?,?,?,?,?)")) {
            ps.setString(1,tarjeta); ps.setString(2,cliente); ps.setString(3,empleado); ps.setString(4,matriculas); ps.setString(5,paquete); ps.setDouble(6,precio); ps.setDate(7,Date.valueOf(fecha)); ps.executeUpdate();
        }
        historial.apilar(new Servicio(tarjeta,cliente,empleado,matriculas,paquete,precio,fecha));
    }
    public static Servicio deshacerUltimo() { return historial.desapilar(); }
    public static PilaServicio obtenerTodos() { return historial; }
    public static PilaServicio obtenerPorTarjeta(String tarjeta) { return historial.filtrarPorTarjeta(tarjeta); }
    public static int contarServiciosTarjeta(String tarjeta) { return historial.contarPorTarjeta(tarjeta); }
    public static double obtenerTotalIngresos() { return historial.calcularTotalIngresos(); }
}
