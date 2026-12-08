package mx.edu.utez.integradoraestructuradatos.estructurasDatos.tda;

public class Usuario {
    public String usuario;
    public String contrasena;
    public String rol;

    public Usuario(String usuario, String contrasena) { this(usuario, contrasena, "VENDEDOR"); }
    public Usuario(String usuario, String contrasena, String rol) {
        this.usuario = usuario; this.contrasena = contrasena; this.rol = rol;
    }
}
