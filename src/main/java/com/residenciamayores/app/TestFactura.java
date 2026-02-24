package com.residenciamayores.app;

import com.residenciamayores.model.*;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public class TestFactura {

    public static void main(String[] args) {
        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            Residente residente = em.find(Residente.class, 1L);
            if (residente == null) {
                throw new IllegalStateException("No se encontró el residente con ID 1");
            }

            CatalogoGasto estanciaIndiv = new CatalogoGasto(
                    "ESTANCIA_INDIV",
                    "Estancia habitación individual (día)",
                    TipoGasto.ESTANCIA,
                    new BigDecimal("50.00")
            );
            em.persist(estanciaIndiv);

            CatalogoGasto peluqueria = new CatalogoGasto(
                    "SERV_PELU",
                    "Servicio de peluquería",
                    TipoGasto.SERVICIO,
                    new BigDecimal("12.00")
            );
            em.persist(peluqueria);

            Factura factura = new Factura(residente, LocalDate.now());
            factura.setPeriodoInicio(LocalDate.of(2025, 1, 1));
            factura.setPeriodoFin(LocalDate.of(2025, 1, 31));

            em.persist(factura);

            LineaFactura lineaEstancia = new LineaFactura(
                    estanciaIndiv,
                    "Estancia habitación individual (enero, 30 días)",
                    estanciaIndiv.getPrecioBase(),
                    new BigDecimal("30")
            );
            factura.addLinea(lineaEstancia);
            em.persist(lineaEstancia);

            LineaFactura lineaPelu = new LineaFactura(
                    peluqueria,
                    "Peluquería (2 servicios)",
                    peluqueria.getPrecioBase(),
                    new BigDecimal("2")
            );
            factura.addLinea(lineaPelu);
            em.persist(lineaPelu);

            BigDecimal total = factura.getLineas().stream()
                    .map(LineaFactura::getImporteTotal)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            factura.setTotal(total);
            factura.setEstado(EstadoFactura.EMITIDA);

            em.getTransaction().commit();

            System.out.println("Factura creada con ID: " + factura.getId());
            System.out.println("Total factura.jrxml: " + factura.getTotal());

        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();
        } finally {
            em.close();
            emf.close();
        }
    }
}
