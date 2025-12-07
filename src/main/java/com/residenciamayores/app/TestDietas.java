package com.residenciamayores.app;

import com.residenciamayores.model.*;
import jakarta.persistence.*;

public class TestDietas {

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // Coger al residente con ID 1
            Residente r = em.find(Residente.class, 1L);

            if (r == null) {
                System.out.println("No existe residente con ID 1");
                return;
            }

            // Añadirle una dieta
            r.addDieta(TipoDieta.BLANDA, "Molestias gástricas temporales");

            em.persist(r);

            em.getTransaction().commit();
            System.out.println("Dieta añadida correctamente.");

        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();
        } finally {
            em.close();
            emf.close();
        }
    }
}
