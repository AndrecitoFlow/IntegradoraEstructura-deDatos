package mx.edu.utez.integradoraestructuradatos.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.util.Base64;

public class PasswordUtil {
    private static final int ITERACIONES = 120000;
    private static final int BITS = 256;
    private PasswordUtil() { }

    public static String hash(String password) {
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, ITERACIONES, BITS);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            return ITERACIONES + ":" + Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("No fue posible proteger la contraseña", e);
        }
    }

    public static boolean verificar(String password, String almacenada) {
        try {
            String[] partes = almacenada.split(":");
            int iteraciones = Integer.parseInt(partes[0]);
            byte[] salt = Base64.getDecoder().decode(partes[1]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[2]);
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iteraciones, hashEsperado.length * 8);
            byte[] hashActual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            if (hashActual.length != hashEsperado.length) return false;
            int diferencia = 0;
            for (int i = 0; i < hashActual.length; i++) diferencia |= hashActual[i] ^ hashEsperado[i];
            return diferencia == 0;
        } catch (Exception e) {
            return false;
        }
    }
}
