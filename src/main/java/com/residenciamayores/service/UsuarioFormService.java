package com.residenciamayores.service;

import com.residenciamayores.model.Usuario;
import com.residenciamayores.repository.UsuarioRepository;
import com.residenciamayores.util.JPAUtil;

import jakarta.persistence.EntityManager;

/**
 * @author Pablo Hilario
 */
public class UsuarioFormService {

    private final UsuarioRepository repo = new UsuarioRepository();

    public Usuario obtenerPorUsername(String username) {
        return repo.findByUsername(username);
    }

    public void guardar(Usuario usuario) {

        // Validación de username único
        Usuario existente = repo.findByUsername(usuario.getUsername());

        if (existente != null && !existente.getId().equals(usuario.getId())) {
            throw new IllegalStateException("El nombre de usuario ya existe.");
        }

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            if (usuario.getId() == null) {
                em.persist(usuario);
            } else {
                em.merge(usuario);
            }

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
