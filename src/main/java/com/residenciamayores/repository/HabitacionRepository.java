package com.residenciamayores.repository;

import com.residenciamayores.model.*;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class HabitacionRepository {

    public List<Habitacion> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT h FROM Habitacion h ORDER BY h.planta, h.numero", Habitacion.class)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Habitacion findByIdWithResidentes(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            // JOIN FETCH para residentes actuales (mappedBy "habitacionActual")
            return em.createQuery(
                            "SELECT h FROM Habitacion h " +
                                    "LEFT JOIN FETCH h.residentesActuales r " +
                                    "WHERE h.id = :id",
                            Habitacion.class
                    )
                    .setParameter("id", id)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public List<Habitacion> filtrar(Integer numero, Integer planta, TipoHabitacion tipo, EstadoHabitacion estado) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql =
                    "SELECT h FROM Habitacion h " +
                            "WHERE (:numero IS NULL OR h.numero = :numero) " +
                            "AND (:planta IS NULL OR h.planta = :planta) " +
                            "AND (:tipo IS NULL OR h.tipo = :tipo) " +
                            "AND (:estado IS NULL OR h.estado = :estado) " +
                            "ORDER BY h.planta, h.numero";

            TypedQuery<Habitacion> q = em.createQuery(jpql, Habitacion.class);
            q.setParameter("numero", numero);
            q.setParameter("planta", planta);
            q.setParameter("tipo", tipo);
            q.setParameter("estado", estado);

            return q.getResultList();
        } finally {
            em.close();
        }
    }

    public void saveOrUpdate(Habitacion h) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (h.getId() == null) em.persist(h);
            else em.merge(h);
            em.getTransaction().commit();
        } catch (Exception ex) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw ex;
        } finally {
            em.close();
        }
    }

    public Habitacion findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Habitacion.class, id);
        } finally {
            em.close();
        }
    }

    public boolean existeNumeroEnPlanta(int numero, int planta, Long excludeId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            String jpql = "SELECT COUNT(h) FROM Habitacion h " +
                    "WHERE h.numero = :numero AND h.planta = :planta";

            if (excludeId != null) {
                jpql += " AND h.id <> :id";
            }

            TypedQuery<Long> q = em.createQuery(jpql, Long.class)
                    .setParameter("numero", numero)
                    .setParameter("planta", planta);

            if (excludeId != null) {
                q.setParameter("id", excludeId);
            }

            return q.getSingleResult() > 0;
        } finally {
            em.close();
        }
    }

}
