package com.residenciamayores.service;

import com.residenciamayores.model.*;
import com.residenciamayores.repository.*;

import java.util.List;

public class ResidenteFichaService {

    private final ResidenteRepository residenteRepository = new ResidenteRepository();
    private final ActividadInscripcionRepository actividadInscripcionRepository = new ActividadInscripcionRepository();
    private final ActividadRepository actividadRepository = new ActividadRepository();
    private final DietaHistorialRepository dietaRepository = new DietaHistorialRepository();
    private final ApoyoResidenteRepository apoyoRepository = new ApoyoResidenteRepository();

    public Residente obtenerResidente(Long residenteId) {
        return residenteRepository.findById(residenteId);
    }

    public List<ActividadInscripcion> obtenerActividades(Long residenteId) {
        return actividadInscripcionRepository.findActivasByResidente(residenteId);
    }

    public List<DietaHistorial> obtenerDietas(Long residenteId) {
        return dietaRepository.findByResidente(residenteId);
    }

    public List<ApoyoResidente> obtenerApoyos(Long residenteId) {
        return apoyoRepository.findByResidente(residenteId);
    }

    public void asignarNuevaDieta(Long residenteId, TipoDieta tipo, String obs) {

        Residente r = residenteRepository.findById(residenteId);

        List<DietaHistorial> dietas = dietaRepository.findByResidente(residenteId);

        for (DietaHistorial d : dietas) {
            if (d.isActiva()) {
                d.setActiva(false);
                d.setFechaFin(java.time.LocalDate.now());
                dietaRepository.save(d);
            }
        }

        DietaHistorial nueva = new DietaHistorial(r, tipo, obs);
        dietaRepository.save(nueva);
    }

    public void finalizarDieta(Long dietaId) {
        DietaHistorial d = dietaRepository.findById(dietaId);
        d.setActiva(false);
        d.setFechaFin(java.time.LocalDate.now());
        dietaRepository.save(d);
    }

    public void inscribirActividad(Long residenteId, Actividad actividad, String notas) {

        Residente r = residenteRepository.findById(residenteId);

        ActividadInscripcion ai = new ActividadInscripcion(r, actividad);
        ai.setNotas(notas);

        actividadInscripcionRepository.save(ai);
    }

    public void finalizarActividad(Long inscripcionId) {

        ActividadInscripcion ai = actividadInscripcionRepository.findById(inscripcionId);

        ai.setActiva(false);
        ai.setFechaFin(java.time.LocalDate.now());

        actividadInscripcionRepository.save(ai);
    }

    public void inscribirApoyo(Long residenteId,
                               Apoyo apoyo,
                               String intensidad,
                               String observaciones) {

        Residente r = residenteRepository.findById(residenteId);

        ApoyoResidente ar = new ApoyoResidente(r, apoyo);
        ar.setFechaInicio(java.time.LocalDate.now());
        ar.setIntensidad(intensidad);
        ar.setObservaciones(observaciones);

        apoyoRepository.save(ar);
    }

    public void finalizarApoyo(Long apoyoResidenteId) {

        ApoyoResidente ar = apoyoRepository.findById(apoyoResidenteId);

        ar.setFechaFin(java.time.LocalDate.now());

        apoyoRepository.save(ar);
    }

}
