package com.residenciamayores.service;

import com.residenciamayores.model.Habitacion;
import com.residenciamayores.repository.HabitacionRepository;

public class HabitacionFormService {

    private final HabitacionRepository repo = new HabitacionRepository();

    public Habitacion obtenerPorId(Long id) {
        return repo.findById(id);
    }

    public void guardar(Habitacion h) {

        // Validación de negocio mínima
        if (repo.existeNumeroEnPlanta(h.getNumero(), h.getPlanta(), h.getId())) {
            throw new IllegalStateException(
                    "Ya existe una habitación con ese número en la misma planta."
            );
        }

        repo.saveOrUpdate(h);
    }
}
