package com.residenciamayores.repository;

import com.residenciamayores.model.DietaHistorial;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class DietaHistorialRepository {

    public List<DietaHistorial> findByResidente(Long residenteId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                            """
                            SELECT d
                            FROM DietaHistorial d
                            WHERE d.residente.id = :id
                            ORDER BY d.fechaInicio DESC
                            """,
                            DietaHistorial.class
                    ).setParameter("id", residenteId)
                    .getResultList();
        } finally {
            em.close();
        }
    }

    public DietaHistorial findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(DietaHistorial.class, id);
        } finally {
            em.close();
        }
    }

    public void save(DietaHistorial dieta) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            if (dieta.getId() == null) {
                em.persist(dieta);
            } else {
                em.merge(dieta);
            }
            em.getTransaction().commit();
        } finally {
            em.close();
        }
    }
}
