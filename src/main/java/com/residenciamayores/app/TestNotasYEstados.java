package com.residenciamayores.app;

import com.residenciamayores.model.*;
import jakarta.persistence.*;

public class TestNotasYEstados {

    public static void main(String[] args) {

        EntityManagerFactory emf = Persistence.createEntityManagerFactory("resimasPU");
        EntityManager em = emf.createEntityManager();

        try {
            em.getTransaction().begin();

            // 1️⃣ Buscar un residente ya existente (ID = 1 por ejemplo)
            Residente residente = em.find(Residente.class, 1L);

            if (residente == null) {
                throw new RuntimeException("No existe un residente con ID 1. Crea uno antes.");
            }

            // 2️⃣ Crear un usuario autor (por ejemplo, un sanitario)
            Usuario usuario = new Usuario("sanitario1", "password123", RolUsuario.SANITARIO);
            em.persist(usuario);

            // 3️⃣ Crear una nota del residente
            NotaResidente nota = new NotaResidente(
                    residente,
                    usuario,
                    "El residente muestra una ligera mejoría. Sigue con control diario."
            );
            em.persist(nota);

            // 4️⃣ Registrar un cambio de estado del residente
            EstadoResidente estadoAnterior = residente.getEstado();
            EstadoResidente estadoNuevo = EstadoResidente.HOSPITALIZADO;

            // Cambiar el estado en la entidad residente
            residente.setEstado(estadoNuevo);

            // Crear historial del estado
            EstadoResidenteHistorial historial = new EstadoResidenteHistorial(
                    residente,
                    estadoAnterior,
                    estadoNuevo,
                    usuario.getUsername(),
                    "Traslado al hospital para revisión médica."
            );
            em.persist(historial);

            em.getTransaction().commit();
            System.out.println("✔ Test completado correctamente.");

        } catch (Exception e) {
            e.printStackTrace();
            em.getTransaction().rollback();

        } finally {
            em.close();
            emf.close();
        }
    }
}
