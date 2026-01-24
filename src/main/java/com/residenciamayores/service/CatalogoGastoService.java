package com.residenciamayores.service;

import com.residenciamayores.model.CatalogoGasto;
import com.residenciamayores.repository.CatalogoGastoRepository;

import java.util.List;

public class CatalogoGastoService {

    private final CatalogoGastoRepository repo = new CatalogoGastoRepository();

    public List<CatalogoGasto> obtenerActivos() {
        return repo.findActivos();
    }

    public CatalogoGasto obtenerPorId(Long id) {
        return repo.findById(id);
    }
}
