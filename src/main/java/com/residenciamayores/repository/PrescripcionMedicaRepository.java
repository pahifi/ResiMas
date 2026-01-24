package com.residenciamayores.repository;

import com.residenciamayores.model.PrescripcionMedica;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class PrescripcionMedicaRepository {

    public List<Object[]> resumenPorResidentes(List<Long> residenteIds) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // Hibernate soporta CASE WHEN en JPQL
            return em.createQuery(
                            "SELECT p.residente.id, COUNT(p), " +
                                    "SUM(CASE WHEN p.activa = true THEN 1 ELSE 0 END), " +
                                    "MAX(p.fecha) " +
                                    "FROM PrescripcionMedica p " +
                                    "WHERE p.residente.id IN :ids " +
                                    "GROUP BY p.residente.id",
                            Object[].class
                    ).setParameter("ids", residenteIds)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<PrescripcionMedica> findByResidenteId(Long residenteId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("""
            SELECT DISTINCT p
            FROM PrescripcionMedica p
            LEFT JOIN FETCH p.medicaciones mp
            LEFT JOIN FETCH mp.medicacion
            WHERE p.residente.id = :rid
            ORDER BY p.fecha DESC
        """, PrescripcionMedica.class)
                    .setParameter("rid", residenteId)
                    .getResultList();
        } finally {
            em.close();
        }
    }


    public PrescripcionMedica findByIdWithMedicaciones(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT DISTINCT p FROM PrescripcionMedica p " +
                                    "LEFT JOIN FETCH p.medicaciones mp " +
                                    "LEFT JOIN FETCH mp.medicacion m " +
                                    "WHERE p.id = :id",
                            PrescripcionMedica.class
                    ).setParameter("id", id)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public void saveOrUpdate(PrescripcionMedica p) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (p.getId() == null) em.persist(p);
            else em.merge(p);
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally {
            em.close();
        }
    }
}
