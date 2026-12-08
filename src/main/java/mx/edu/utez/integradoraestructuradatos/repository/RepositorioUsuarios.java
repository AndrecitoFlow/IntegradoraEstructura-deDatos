package mx.edu.utez.integradoraestructuradatos.repository;

import mx.edu.utez.integradoraestructuradatos.config.ConexionBD;
import mx.edu.utez.integradoraestructuradatos.security.PasswordUtil;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.tda.Usuario;
import java.sql.*;

public class RepositorioUsuarios {
    public static void inicializar() throws SQLException {
        crearUsuarioInicial("admin", "Admin123!", "ADMINISTRADOR");
        crearUsuarioInicial("vendedor", "Vendedor123!", "VENDEDOR");
    }

    private static void crearUsuarioInicial(String usuario, String password, String rol) throws SQLException {
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement consulta = cn.prepareStatement("SELECT id FROM usuarios WHERE usuario = ?")) {
            consulta.setString(1, usuario);
            try (ResultSet rs = consulta.executeQuery()) { if (rs.next()) return; }
        }
        try (Connection cn = ConexionBD.obtenerConexion();
             PreparedStatement ps = cn.prepareStatement("INSERT INTO usuarios(usuario, password_hash, rol) VALUES(?,?,?)")) {
            ps.setString(1, usuario); ps.setString(2, PasswordUtil.hash(password)); ps.setString(3, rol); ps.executeUpdate();
        }
    }

    public static Usuario autenticar(String usuario, String password) throws SQLException {
        String sql = "SELECT usuario, password_hash, rol FROM usuarios WHERE usuario = ? AND activo = 1";
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verificar(password, rs.getString("password_hash"))) {
                    return new Usuario(rs.getString("usuario"), null, rs.getString("rol"));
                }
            }
        }
        return null;
    }

    public static boolean existeUsuario(String usuario) throws SQLException {
        try (Connection cn = ConexionBD.obtenerConexion(); PreparedStatement ps = cn.prepareStatement("SELECT 1 FROM usuarios WHERE usuario=?")) {
            ps.setString(1, usuario); try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }
}
