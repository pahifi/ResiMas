package com.residenciamayores.service;

import com.residenciamayores.model.Usuario;
import com.residenciamayores.repository.UsuarioRepository;
import com.residenciamayores.util.PasswordUtil;


/**
 *
 * @author Pablo Hilario
 */

public class AuthService {

    private final UsuarioRepository repo = new UsuarioRepository();

    public Usuario login(String username, String passwordPlana) {

        Usuario u = repo.findByUsername(username);

        if (u == null) {
            return null;
        }

        boolean ok = PasswordUtil.comprobarPassword(passwordPlana, u.getPasswordCodificada());

        if (!ok) {
            return null;
        }

        return u;
    }
}
