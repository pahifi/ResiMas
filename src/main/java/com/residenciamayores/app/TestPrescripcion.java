package com.residenciamayores.app;

import com.residenciamayores.model.*;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TestPrescripcion {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // 1️⃣ Buscar un residente existente
            Residente residente = em.find(Residente.class, 1L);

            if (residente == null) {
                System.out.println("❌ No existe un residente con ID 1. Crea primero un residente.");
                return;
            }

            // 2️⃣ Crear dos medicaciones del catálogo
            Medicacion paracetamol = new Medicacion("Paracetamol", ViaAdministracion.ORAL);
            paracetamol.setDescripcion("Analgesico común");
            paracetamol.setPrecioUnidad(new BigDecimal("0.15"));
            paracetamol.setRequiereReceta(false);

            Medicacion amoxicilina = new Medicacion("Amoxicilina", ViaAdministracion.ORAL);
            amoxicilina.setDescripcion("Antibiótico");
            amoxicilina.setPrecioUnidad(new BigDecimal("0.32"));
            amoxicilina.setRequiereReceta(true);

            em.persist(paracetamol);
            em.persist(amoxicilina);

            // 3️⃣ Crear una prescripción médica
            PrescripcionMedica prescripcion = new PrescripcionMedica(residente, LocalDate.now());
            prescripcion.setMedico("Dra. Martínez");
            prescripcion.setDiagnostico("Infección respiratoria");
            prescripcion.setObservaciones("Revisar evolución en 72 horas");

            em.persist(prescripcion);

            // 4️⃣ Crear las líneas de medicaciones prescritas
            MedicacionPrescrita p1 = new MedicacionPrescrita(prescripcion, paracetamol);
            p1.setDosis("650 mg");
            p1.setFrecuencia("Cada 8 horas");
            p1.setFechaInicio(LocalDate.now());
            p1.setFacturable(false);
            p1.setIndicaciones("Tomar con agua");

            MedicacionPrescrita p2 = new MedicacionPrescrita(prescripcion, amoxicilina);
            p2.setDosis("500 mg");
            p2.setFrecuencia("Cada 12 horas");
            p2.setFechaInicio(LocalDate.now());
            p2.setFacturable(true);
            p2.setIndicaciones("Respetar las horas entre tomas");

            em.persist(p1);
            em.persist(p2);

            // 5️⃣ Añadir los medicamentos a la lista de la prescripción (bidireccional)
            prescripcion.getMedicaciones().add(p1);
            prescripcion.getMedicaciones().add(p2);

            // 6️⃣ Confirmar los cambios
            em.getTransaction().commit();

            System.out.println("✅ Prescripción creada correctamente");
            System.out.println("➡ Residente: " + residente.getNombre());
            System.out.println("➡ Medicaciones prescritas:");
            System.out.println("   - " + paracetamol.getNombre());
            System.out.println("   - " + amoxicilina.getNombre());

        } catch (Exception e) {
            em.getTransaction().rollback();
            System.out.println("❌ ERROR al crear la prescripción:");
            e.printStackTrace();
        } finally {
            em.close();
            emf.close();
        }
    }
}

