package com.residenciamayores.repository;

import com.residenciamayores.model.LineaFactura;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

public class LineaFacturaRepository {

    public LineaFactura findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(LineaFactura.class, id);
        } finally {
            em.close();
        }
    }

    public void save(LineaFactura linea) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (linea.getId() == null) em.persist(linea);
            else em.merge(linea);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void delete(LineaFactura linea) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            LineaFactura managed = em.find(LineaFactura.class, linea.getId());
            if (managed != null) em.remove(managed);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
