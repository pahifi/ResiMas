package com.residenciamayores.app;

import com.residenciamayores.model.*;
import jakarta.persistence.*;

import java.time.LocalDate;

public class TestApoyos {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            Residente residente = em.find(Residente.class, 1L);
            if (residente == null) {
                System.out.println("No se ha encontrado el residente con ID 1.");
                em.getTransaction().rollback();
                return;
            }

            Apoyo apoyo = new Apoyo("Ayuda en la deambulación", TipoApoyo.PERSONAL);
            apoyo.setDescripcion("Necesita ayuda para desplazarse por el centro.");
            em.persist(apoyo);

            ApoyoResidente ar = new ApoyoResidente(residente, apoyo);
            ar.setFechaInicio(LocalDate.now());
            ar.setIntensidad("Diario");
            ar.setObservaciones("Precisa supervisión constante al caminar.");

            em.persist(ar);

            em.getTransaction().commit();

            System.out.println("Apoyo asignado correctamente al residente.");

        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();
        } finally {
            em.close();
            emf.close();
        }
    }
}
