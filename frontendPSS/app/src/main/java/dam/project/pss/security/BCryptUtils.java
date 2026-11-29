package dam.project.pss.security;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class BCryptUtils {

    private static final int COST_FACTOR = 10;

    /**
     * Cifra un texto plano (contraseña o PIN) usando BCrypt.
     */
    public static String hash(String plainText) {
        if (plainText == null || plainText.isEmpty()) {
            return "";
        }
        return BCrypt.withDefaults().hashToString(COST_FACTOR, plainText.toCharArray());
    }

    /**
     * Verifica si un texto plano ingresado coincide con un hash BCrypt almacenado.
     */
    public static boolean verify(String plainText, String hashedPassword) {
        if (plainText == null || hashedPassword == null || hashedPassword.isEmpty()) {
            return false;
        }
        try {
            BCrypt.Result result = BCrypt.verifyer().verify(plainText.toCharArray(), hashedPassword);
            return result.verified;
        } catch (Exception e) {
            return false;
        }
    }
}
