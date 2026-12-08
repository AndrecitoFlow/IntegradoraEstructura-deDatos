package mx.edu.utez.integradoraestructuradatos.repository;

import mx.edu.utez.integradoraestructuradatos.config.ConexionBD;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.ListaTarjeta;
import mx.edu.utez.integradoraestructuradatos.estructurasDatos.tda.Tarjeta;
import java.sql.*;

public class RepositorioTarjeta {
    private static ListaTarjeta tarjetas = new ListaTarjeta();
    public static synchronized void inicializar() throws SQLException {
        tarjetas = new ListaTarjeta();
        try(Connection cn=ConexionBD.obtenerConexion(); Statement st=cn.createStatement(); ResultSet rs=st.executeQuery("SELECT numero_binario FROM tarjetas ORDER BY numero_binario")) {
            while(rs.next()) tarjetas.insertar(new Tarjeta(rs.getString(1)));
        }
        if (tarjetas.estaVacia()) {
            registrar("00000001"); registrar("00000010"); registrar("00000011"); registrar("00000100");
        }
    }
    public static boolean existeTarjeta(String numero) { return numero != null && tarjetas.busquedaBinaria(numero)!=null; }
    public static boolean esBinarioValido(String numero) {
        if(numero==null || numero.length()!=8) return false;
        for(int i=0;i<numero.length();i++) if(numero.charAt(i)!='0' && numero.charAt(i)!='1') return false;
        return true;
    }
    public static synchronized void registrar(String numero) throws SQLException {
        if(!esBinarioValido(numero)) throw new IllegalArgumentException("La tarjeta debe tener 8 dígitos binarios.");
        if(existeTarjeta(numero)) throw new IllegalArgumentException("La tarjeta ya está registrada.");
        try(Connection cn=ConexionBD.obtenerConexion(); PreparedStatement ps=cn.prepareStatement("INSERT INTO tarjetas(numero_binario) VALUES(?)")) { ps.setString(1,numero); ps.executeUpdate(); }
        tarjetas.insertar(new Tarjeta(numero));
    }
    public static synchronized boolean eliminar(String numero) throws SQLException {
        try(Connection cn=ConexionBD.obtenerConexion(); PreparedStatement ps=cn.prepareStatement("DELETE FROM tarjetas WHERE numero_binario=? AND NOT EXISTS (SELECT 1 FROM servicios WHERE numero_tarjeta=?)")) {
            ps.setString(1,numero); ps.setString(2,numero); if(ps.executeUpdate()==0) return false;
        }
        return tarjetas.eliminar(numero);
    }
    public static ListaTarjeta obtenerTodas() { return tarjetas; }
}
