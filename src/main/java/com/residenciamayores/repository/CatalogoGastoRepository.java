package com.residenciamayores.repository;

import com.residenciamayores.model.CatalogoGasto;
import com.residenciamayores.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.util.List;

public class CatalogoGastoRepository {

    public List<CatalogoGasto> findActivos() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("""
                SELECT c
                FROM CatalogoGasto c
                WHERE c.activo = true
                ORDER BY c.tipo, c.descripcion
            """, CatalogoGasto.class).getResultList();
        } finally {
            em.close();
        }
    }

    public CatalogoGasto findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.find(CatalogoGasto.class, id);
        } finally {
            em.close();
        }
    }
}
