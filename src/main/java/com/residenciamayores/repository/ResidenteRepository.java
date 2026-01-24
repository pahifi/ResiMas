package com.residenciamayores.repository;

import com.residenciamayores.model.Residente;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ResidenteRepository {

    public List<Residente> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT r FROM Residente r LEFT JOIN FETCH r.habitacionActual ORDER BY r.apellidos, r.nombre",
                    Residente.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Residente findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT r FROM Residente r LEFT JOIN FETCH r.habitacionActual WHERE r.id = :id",
                            Residente.class
                    ).setParameter("id", id)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public boolean existsByDni(String dni) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                    "SELECT COUNT(r) FROM Residente r WHERE r.dni = :dni",
                    Long.class
            ).setParameter("dni", dni).getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }

    public boolean existsByDniAndNotId(String dni, Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(r) FROM Residente r WHERE r.dni = :dni AND r.id <> :id",
                            Long.class
                    )
                    .setParameter("dni", dni)
                    .setParameter("id", id)
                    .getSingleResult();
            return count > 0;
        } finally {
            em.close();
        }
    }


    public void save(Residente r) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (r.getId() == null) {
                em.persist(r);
            } else {
                em.merge(r);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public List<Residente> findSinHabitacion() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT r FROM Residente r WHERE r.habitacionActual IS NULL ORDER BY r.apellidos, r.nombre",
                    Residente.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public void saveOrUpdate(Residente r) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (r.getId() == null) em.persist(r);
            else em.merge(r);
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally {
            em.close();
        }
    }

    public List<Residente> findAllWithPrescripciones() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    " SELECT DISTINCT r FROM Residente r LEFT JOIN FETCH r.prescripciones ORDER BY r.apellidos, r.nombre ",
                    Residente.class
            ).getResultList();
        } finally {
            em.close();
        }
    }


}
