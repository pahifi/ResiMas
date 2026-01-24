package com.residenciamayores.service;

import com.residenciamayores.model.Residente;
import com.residenciamayores.repository.ResidenteRepository;

public class ResidenteFormService {

    private final ResidenteRepository repository = new ResidenteRepository();

    public Residente obtenerPorId(Long id) {
        return repository.findById(id);
    }

    public void guardar(Residente r) {

        if (r.getDni() == null || r.getDni().isBlank()) {
            throw new IllegalStateException("El DNI es obligatorio.");
        }

        if (r.getId() == null) {

            if (repository.existsByDni(r.getDni())) {
                throw new IllegalStateException("Ya existe un residente con ese DNI.");
            }
        } else {

            if (repository.existsByDniAndNotId(r.getDni(), r.getId())) {
                throw new IllegalStateException("Ya existe otro residente con ese DNI.");
            }
        }

        repository.save(r);
    }

}
