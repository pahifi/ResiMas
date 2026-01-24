package com.residenciamayores.service;

import com.residenciamayores.model.Residente;
import com.residenciamayores.repository.ResidenteRepository;

import java.util.List;

public class HistorialClinicoService {

    private final ResidenteRepository residenteRepo = new ResidenteRepository();

    public List<Residente> obtenerResidentesBase() {
        return residenteRepo.findAllWithPrescripciones();
    }
}
