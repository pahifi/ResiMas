package com.residenciamayores.repository;

import com.residenciamayores.model.Habitacion;
import com.residenciamayores.model.MovimientoHabitacion;
import com.residenciamayores.model.Residente;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;

public class MovimientoHabitacionRepository {

    public void save(MovimientoHabitacion mov) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(mov);
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally {
            em.close();
        }
    }

    public MovimientoHabitacion findMovimientoActivoPorResidente(Long residenteId) {

        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT m FROM MovimientoHabitacion m " +
                                    "WHERE m.residente.id = :resId AND m.fechaSalida IS NULL",
                            MovimientoHabitacion.class
                    )
                    .setParameter("resId", residenteId)
                    .getResultStream()
                    .findFirst()
                    .orElse(null);

        } finally {
            em.close();
        }
    }

    public void cerrarMovimiento(MovimientoHabitacion mov, LocalDate fechaSalida) {

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            mov.setFechaSalida(fechaSalida);
            em.merge(mov);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void crearMovimiento(
            Residente residente,
            Habitacion habitacion,
            LocalDate fechaEntrada,
            String motivo
    ) {

        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            MovimientoHabitacion mov = new MovimientoHabitacion();
            mov.setResidente(residente);
            mov.setHabitacion(habitacion);
            mov.setFechaEntrada(fechaEntrada);
            mov.setMotivo(motivo);

            em.persist(mov);
            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }


}
