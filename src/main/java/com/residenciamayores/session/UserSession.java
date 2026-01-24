package com.residenciamayores.session;

import com.residenciamayores.model.Usuario;


/**
 *
 * @author Pablo Hilario
 */

public class UserSession {

    private static Usuario usuario;

    public static void setUsuario(Usuario u) {
        usuario = u;
    }

    public static Usuario getUsuario() {
        return usuario;
    }

    public static void clear() {
        usuario = null;
    }
}
