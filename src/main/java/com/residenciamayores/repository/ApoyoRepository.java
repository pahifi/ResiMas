package com.residenciamayores.repository;

import com.residenciamayores.model.Apoyo;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ApoyoRepository {

    public List<Apoyo> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT a FROM Apoyo a ORDER BY a.nombre",
                    Apoyo.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    public void save(Apoyo apoyo) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(apoyo);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
