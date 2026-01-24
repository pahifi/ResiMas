package com.residenciamayores.service;

import com.residenciamayores.model.RolUsuario;
import com.residenciamayores.model.Usuario;
import com.residenciamayores.repository.UsuarioRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author Pablo Hilario
 */

public class UsuarioService {

    private final UsuarioRepository repo = new UsuarioRepository();

    public List<Usuario> obtenerTodos() {
        return repo.findAll();
    }

    public Usuario obtenerPorUsername(String username) {
        return repo.findByUsername(username);
    }

    public List<Usuario> filtrar(
            List<Usuario> usuarios,
            String texto,
            RolUsuario rol
    ) {
        return usuarios.stream()
                .filter(u -> {
                    boolean coincideTexto =
                            texto == null || texto.isBlank()
                                    || u.getUsername()
                                    .toLowerCase()
                                    .contains(texto.toLowerCase());

                    boolean coincideRol =
                            rol == null || u.getRol() == rol;

                    return coincideTexto && coincideRol;
                })
                .collect(Collectors.toList());
    }

    public void eliminar(Usuario usuario) {
        repo.delete(usuario);
    }

}
