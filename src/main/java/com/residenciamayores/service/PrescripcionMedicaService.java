package com.residenciamayores.service;

import com.residenciamayores.model.PrescripcionMedica;
import com.residenciamayores.repository.PrescripcionMedicaRepository;

import java.util.List;

public class PrescripcionMedicaService {

    private final PrescripcionMedicaRepository repo = new PrescripcionMedicaRepository();

    public List<PrescripcionMedica> obtenerPorResidente(Long residenteId) {
        return repo.findByResidenteId(residenteId);
    }

    public PrescripcionMedica obtenerPorIdConMedicaciones(Long prescripcionId) {
        return repo.findByIdWithMedicaciones(prescripcionId);
    }

    public void guardar(PrescripcionMedica p) {
        repo.saveOrUpdate(p);
    }
}
