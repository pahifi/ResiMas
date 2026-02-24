package com.residenciamayores.app;

import com.residenciamayores.model.*;
import jakarta.persistence.*;

public class TestActividad {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            Actividad actividad = new Actividad("Terapia Musical");
            actividad.setMonitor("Laura Gómez");
            actividad.setDescripcion("Sesión grupal de estimulación cognitiva");
            em.persist(actividad);

            Residente residente = em.find(Residente.class, 1L);

            ActividadInscripcion insc = new ActividadInscripcion(residente, actividad);
            insc.setNotas("Recomendado por el ATS");

            em.persist(insc);

            em.getTransaction().commit();

            System.out.println("Residente inscrito a la actividad correctamente.");

        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();
        } finally {
            em.close();
            emf.close();
        }
    }
}
