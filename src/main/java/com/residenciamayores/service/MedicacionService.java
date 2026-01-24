package com.residenciamayores.service;

import com.residenciamayores.model.Medicacion;
import com.residenciamayores.repository.MedicacionRepository;

import java.util.List;

public class MedicacionService {

    private final MedicacionRepository repo = new MedicacionRepository();

    public List<Medicacion> obtenerTodas() {
        return repo.findAll();
    }

    public Medicacion obtenerPorId(Long id) {
        return repo.findById(id);
    }

    public void guardar(Medicacion m) {
        repo.save(m);
    }

    public void eliminar(Medicacion m) {
        repo.delete(m);
    }
}
