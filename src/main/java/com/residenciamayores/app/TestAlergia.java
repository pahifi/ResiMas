package com.residenciamayores.app;

import com.residenciamayores.model.*;
import jakarta.persistence.*;

import java.time.LocalDate;

public class TestAlergia {

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // Cogemos un residente existente (por ejemplo, el ID 1)
            Residente residente = em.find(Residente.class, 1L);

            // Creamos una alergia nueva
            Alergia gluten = new Alergia("Gluten");
            gluten.setDescripcion("Intolerancia al gluten");
            em.persist(gluten);

            // Creamos la relación
            ResidenteAlergia ra = new ResidenteAlergia(residente, gluten);
            ra.setObservaciones("Evitar pan, pasta, etc.");
            ra.setGravedad("Moderada");
            ra.setFechaDeteccion(LocalDate.now());

            em.persist(ra);

            em.getTransaction().commit();

            System.out.println("Alergia asignada correctamente al residente.");

        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();
        } finally {
            em.close();
            emf.close();
        }
    }
}
