package com.residenciamayores.repository;

import com.residenciamayores.model.ApoyoResidente;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ApoyoResidenteRepository {

    public List<ApoyoResidente> findByResidente(Long residenteId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            """
                            SELECT ar
                            FROM ApoyoResidente ar
                            JOIN FETCH ar.apoyo
                            WHERE ar.residente.id = :id
                            ORDER BY ar.fechaInicio DESC
                            """,
                            ApoyoResidente.class
                    ).setParameter("id", residenteId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public ApoyoResidente findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(ApoyoResidente.class, id);
        } finally {
            em.close();
        }
    }

    public void save(ApoyoResidente ar) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.merge(ar);
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }

}
