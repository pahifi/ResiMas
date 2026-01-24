package com.residenciamayores.repository;

import com.residenciamayores.model.Usuario;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

/**
 * @author Pablo Hilario
 */

public class UsuarioRepository {

    public List<Usuario> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT u FROM Usuario u ORDER BY u.username",
                    Usuario.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Usuario findByUsername(String username) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT u FROM Usuario u WHERE u.username = :username",
                            Usuario.class)
                    .setParameter("username", username)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);
        } finally {
            em.close();
        }
    }

    public Usuario findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Usuario.class, id);
        } finally {
            em.close();
        }
    }

    public void delete(Usuario usuario) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Usuario u = em.find(Usuario.class, usuario.getId());
            if (u != null) {
                em.remove(u);
            }

            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

}
