package com.residenciamayores.app;

import com.residenciamayores.model.Residente;
import com.residenciamayores.model.EstadoResidente;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalDate;

public class TestDB {

    public static void main(String[] args) {

        System.out.println("Iniciando prueba de base de datos...");

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            Residente r = new Residente("Juan", "Pérez López", "12345678A");
            r.setTelefono("600123456");
            r.setDireccion("Calle Mayor 12");
            r.setPersonaContacto("María Pérez");
            r.setTelefonoContacto("699112233");
            r.setFechaNacimiento(LocalDate.of(1942, 5, 20));
            r.setFechaIngreso(LocalDate.now());
            r.setEstado(EstadoResidente.ACTIVO);
            r.setGradoDependencia("Grado II");
            r.setTipoDieta("Baja en sal");
            r.setObservaciones("Residente de prueba generado automáticamente.");

            em.persist(r);

            em.getTransaction().commit();

            System.out.println("Residente guardado con ID: " + r.getId());

        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();
        } finally {
            em.close();
            emf.close();
        }

        System.out.println("Finalizado.");
    }
}
