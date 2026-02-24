package com.residenciamayores.repository;

import com.residenciamayores.model.EstadoFactura;
import com.residenciamayores.model.Factura;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class FacturaRepository {

    public List<Factura> findByResidente(Long residenteId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("""
                SELECT f
                FROM Factura f
                WHERE f.residente.id = :rid
                ORDER BY f.fechaEmision DESC
            """, Factura.class)
                    .setParameter("rid", residenteId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public Factura findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Factura.class, id);
        } finally {
            em.close();
        }
    }

    public Factura findByIdWithLineas(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("""
                SELECT f
                FROM Factura f
                LEFT JOIN FETCH f.lineas l
                LEFT JOIN FETCH l.catalogoGasto
                LEFT JOIN FETCH f.residente r
                WHERE f.id = :id
            """, Factura.class)
                    .setParameter("id", id)
                    .getSingleResult();
        } finally {
            em.close();
        }
    }

    public Factura save(Factura f) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Factura managed = (f.getId() == null) ? f : em.merge(f);
            if (f.getId() == null) em.persist(f);
            em.getTransaction().commit();
            return managed;
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Factura factura) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();

            Factura managed = em.find(Factura.class, factura.getId());
            if (managed != null) {
                em.remove(managed);
            }

            em.getTransaction().commit();

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public List<Object[]> totalFacturadoPorMes() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("""
            SELECT
                YEAR(f.periodoFin),
                MONTH(f.periodoFin),
                SUM(f.total)
            FROM Factura f
            WHERE f.estado = :estado
              AND f.periodoFin IS NOT NULL
            GROUP BY YEAR(f.periodoFin), MONTH(f.periodoFin)
            ORDER BY YEAR(f.periodoFin), MONTH(f.periodoFin)
        """, Object[].class)
                    .setParameter("estado", EstadoFactura.EMITIDA)
                    .getResultList();
        } finally {
            em.close();
        }
    }

}
