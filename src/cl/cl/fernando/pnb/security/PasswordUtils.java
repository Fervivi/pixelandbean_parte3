package cl.fernando.pnb.security;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class PasswordUtils {

    private PasswordUtils() { }

    // Hashea una contraseña en SHA-256 y la devuelve en hex
    public static String hash(String plainPassword) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plainPassword.getBytes());
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("No se pudo inicializar SHA-256", e);
        }
    }

    // Verifica una contraseña en texto plano contra el hash almacenado
    public static boolean verify(String plainPassword, String storedHash) {
        String hashed = hash(plainPassword);
        return hashed.equalsIgnoreCase(storedHash);
    }

    // Para detectar si el valor guardado ya parece un SHA-256 (64 chars hex)
    public static boolean isSha256Hash(String value) {
        if (value == null || value.length() != 64) return false;
        return value.matches("[0-9a-fA-F]{64}");
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
