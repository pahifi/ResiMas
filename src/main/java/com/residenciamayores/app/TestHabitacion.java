package com.residenciamayores.app;

import com.residenciamayores.model.*;
import jakarta.persistence.*;

import java.time.LocalDate;

public class TestHabitacion {

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // 1. Crear una habitación nueva
            Habitacion h = new Habitacion();
            h.setNumero(101);
            h.setPlanta(1);
            h.setCapacidadTotal(2);
            h.setEstado(EstadoHabitacion.DISPONIBLE);
            h.setTipo(TipoHabitacion.DOBLE);
            h.setObservaciones("Habitación amplia con ventana al patio");

            em.persist(h);

            // 2. Recuperar un residente existente
            Residente r = em.find(Residente.class, 1L);

            if (r == null) {
                throw new RuntimeException("No existe un residente con ID = 1. Crea uno primero.");
            }

            // 3. Crear un movimiento de entrada
            MovimientoHabitacion mov = new MovimientoHabitacion();
            mov.setResidente(r);
            mov.setHabitacion(h);
            mov.setFechaEntrada(LocalDate.now());
            mov.setMotivo("Ingreso inicial en la residencia");

            em.persist(mov);

            // 4. Añadir movimiento a la lista de la habitación
            h.getMovimientos().add(mov);

            em.getTransaction().commit();

            System.out.println("Habitación y movimiento creados correctamente.");

        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();
        } finally {
            em.close();
            emf.close();
        }
    }
}
