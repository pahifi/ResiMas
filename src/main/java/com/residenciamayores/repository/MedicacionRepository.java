package com.residenciamayores.repository;

import com.residenciamayores.model.Medicacion;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class MedicacionRepository {

    public List<Medicacion> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT m FROM Medicacion m ORDER BY m.nombre",
                    Medicacion.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public Medicacion findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(Medicacion.class, id);
        } finally {
            em.close();
        }
    }

    public void save(Medicacion m) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (m.getId() == null) {
                em.persist(m);
            } else {
                em.merge(m);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

    public void delete(Medicacion m) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Medicacion ref = em.find(Medicacion.class, m.getId());
            if (ref != null) {
                em.remove(ref);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
