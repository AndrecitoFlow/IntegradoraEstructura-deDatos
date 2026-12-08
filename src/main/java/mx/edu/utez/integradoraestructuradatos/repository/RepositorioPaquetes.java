package mx.edu.utez.integradoraestructuradatos.repository;

import mx.edu.utez.integradoraestructuradatos.config.ConexionBD;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.ListaDoblePaquetes;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.nodos.NodoPaquete;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.tda.Paquete;
import java.sql.*;

public class RepositorioPaquetes {
    private static ListaDoblePaquetes paquetes = new ListaDoblePaquetes();

    public static synchronized void inicializar() throws SQLException {
        paquetes = new ListaDoblePaquetes();
        try (Connection cn = ConexionBD.obtenerConexion(); Statement st = cn.createStatement(); ResultSet rs = st.executeQuery("SELECT nombre, descripcion, precio, duracion_minutos FROM paquetes WHERE activo=1 ORDER BY id")) {
            while (rs.next()) paquetes.insertar(new Paquete(rs.getString("nombre"), rs.getString("descripcion"), rs.getDouble("precio"), rs.getInt("duracion_minutos")));
        }
        if (paquetes.estaVacia()) {
            registrar("Lavado Basico", "Lavado exterior, aspirado interior y brillo en llantas", 120, 20);
            registrar("Lavado Completo", "Lavado exterior, aspirado profundo, limpieza de tablero y aromatizante", 200, 35);
            registrar("Encerado Premium", "Lavado completo mas aplicacion de cera protectora y limpieza de motor", 350, 60);
            registrar("Lavado de Vestiduras", "Lavado profundo de asientos, alfombras y cielo con desinfeccion", 500, 90);
        }
    }

    public static boolean existePaquete(String nombre) {
        if (nombre == null) return false;
        NodoPaquete actual = paquetes.cabeza;
        while (actual != null) {
            if (actual.dato.nombre.equalsIgnoreCase(nombre.trim())) return true;
            actual = actual.siguiente;
        }
        return false;
    }
    public static synchronized void registrar(String nombre, String descripcion, double precio, int duracion) throws SQLException {
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement("INSERT INTO paquetes(nombre,descripcion,precio,duracion_minutos) VALUES(?,?,?,?)")) {
            ps.setString(1,nombre); ps.setString(2,descripcion); ps.setDouble(3,precio); ps.setInt(4,duracion); ps.executeUpdate();
        }
        paquetes.insertar(new Paquete(nombre,descripcion,precio,duracion));
    }
    public static Paquete buscar(String nombre) { return paquetes.buscar(nombre); }
    public static synchronized boolean actualizar(String original, String nombre, String descripcion, double precio, int duracion) throws SQLException {
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement("UPDATE paquetes SET nombre=?, descripcion=?, precio=?, duracion_minutos=? WHERE nombre=? AND activo=1")) {
            ps.setString(1,nombre); ps.setString(2,descripcion); ps.setDouble(3,precio); ps.setInt(4,duracion); ps.setString(5,original);
            if (ps.executeUpdate()==0) return false;
        }
        return paquetes.actualizar(original,nombre,descripcion,precio,duracion);
    }
    public static synchronized boolean eliminar(String nombre) throws SQLException {
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement("DELETE FROM paquetes WHERE nombre=? AND activo=1")) {
            ps.setString(1,nombre); if(ps.executeUpdate()==0) return false;
        }
        return paquetes.eliminar(nombre);
    }
    public static ListaDoblePaquetes obtenerTodos() { return paquetes; }
}
