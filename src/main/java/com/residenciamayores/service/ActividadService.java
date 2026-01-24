package com.residenciamayores.service;

import com.residenciamayores.model.Actividad;
import com.residenciamayores.repository.ActividadRepository;

import java.util.List;

public class ActividadService {

    private final ActividadRepository repository = new ActividadRepository();

    public List<Actividad> obtenerTodas() {
        return repository.findAll();
    }

    public void crearActividad(String nombre, String monitor, String descripcion) {

        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la actividad es obligatorio");
        }

        Actividad a = new Actividad();
        a.setNombre(nombre);
        a.setMonitor(monitor);
        a.setDescripcion(descripcion);

        repository.save(a);
    }
}
