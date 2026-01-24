package com.residenciamayores.repository;

import com.residenciamayores.model.ActividadInscripcion;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ActividadInscripcionRepository {

    public List<ActividadInscripcion> findByResidente(Long residenteId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            """
                            SELECT ai
                            FROM ActividadInscripcion ai
                            JOIN FETCH ai.actividad
                            WHERE ai.residente.id = :id
                            ORDER BY ai.fechaInscripcion DESC
                            """,
                            ActividadInscripcion.class
                    ).setParameter("id", residenteId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public List<ActividadInscripcion> findActivasByResidente(Long residenteId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            "SELECT ai FROM ActividadInscripcion ai JOIN FETCH ai.actividad WHERE ai.residente.id = :id AND ai.activa = true ORDER BY ai.fechaInscripcion DESC",
                            ActividadInscripcion.class
                    ).setParameter("id", residenteId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public ActividadInscripcion findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(ActividadInscripcion.class, id);
        } finally {
            em.close();
        }
    }

    public void save(ActividadInscripcion ai) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (ai.getId() == null) {
                em.persist(ai);
            } else {
                em.merge(ai);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

}
