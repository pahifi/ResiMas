package com.residenciamayores.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * @author Pablo Hilario
 */

public class PasswordUtil {

    public static String codificarPassword(String passwordPlana) {
        return BCrypt.hashpw(passwordPlana, BCrypt.gensalt(12));
        
    }

    public static boolean comprobarPassword(String passwordPlana, String passwordCodificada) {
        return BCrypt.checkpw(passwordPlana, passwordCodificada);
    }
}
