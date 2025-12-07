package com.residenciamayores.app;

import com.residenciamayores.model.*;
import com.residenciamayores.util.PasswordUtil;
import jakarta.persistence.*;

/**
 * @author Pablo
 */
public class TestUsuarios {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // Crear usuarios de ejemplo
            Usuario u1 = new Usuario(
                    "admin",
                    PasswordUtil.codificarPassword("admin123"),
                    RolUsuario.DIRECCION
            );

            Usuario u2 = new Usuario(
                    "sanitario",
                    PasswordUtil.codificarPassword("sanitario123"),
                    RolUsuario.SANITARIO
            );

            Usuario u3 = new Usuario(
                    "gestor",
                    PasswordUtil.codificarPassword("gestor123"),
                    RolUsuario.ADMINISTRACION
            );

            em.persist(u1);
            em.persist(u2);
            em.persist(u3);

            em.getTransaction().commit();

            System.out.println("Usuarios creados correctamente.");
            System.out.println("Hash ejemplo (admin): " + u1.getPasswordCodificada());

        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();
        } finally {
            em.close();
            emf.close();
        }
    }
}
