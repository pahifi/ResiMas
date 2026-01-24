package com.residenciamayores.repository;

import com.residenciamayores.model.Actividad;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ActividadRepository {

    public List<Actividad> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT a FROM Actividad a ORDER BY a.nombre",
                    Actividad.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Actividad findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Actividad.class, id);
        } finally {
            em.close();
        }
    }

    public void save(Actividad actividad) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (actividad.getId() == null) {
                em.persist(actividad);
            } else {
                em.merge(actividad);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public boolean existsByNombre(String nombre) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            Long count = em.createQuery(
                            "SELECT COUNT(a) FROM Actividad a WHERE lower(a.nombre) = :nombre",
                            Long.class
                    ).setParameter("nombre", nombre.toLowerCase())
                    .getSingleResult();

            return count > 0;
        } finally {
            em.close();
        }
    }

    public List<Object[]> contarInscripcionesActivasPorActividad() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("""
            SELECT a.nombre, COUNT(ai)
            FROM Actividad a
            LEFT JOIN a.inscripciones ai
            WHERE ai.activa = true
            GROUP BY a.nombre
            ORDER BY a.nombre
        """, Object[].class).getResultList();
        } finally {
            em.close();
        }
    }

}
