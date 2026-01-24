package com.residenciamayores.service;

import com.residenciamayores.model.*;
import com.residenciamayores.repository.*;

import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

public class EstadisticasService {

    private final ResidenteRepository residenteRepo = new ResidenteRepository();
    private final HabitacionRepository habitacionRepo = new HabitacionRepository();
    private final PrescripcionMedicaRepository prescripcionRepo = new PrescripcionMedicaRepository();
    private final ActividadRepository actividadRepo = new ActividadRepository();

    /* ===== KPIs ===== */

    public long totalResidentesActivos() {
        return residenteRepo.findAll().stream()
                .filter(r -> r.getEstado() == EstadoResidente.ACTIVO)
                .count();
    }

    public double porcentajeOcupacion() {
        int capacidadTotal = habitacionRepo.findAll().stream()
                .mapToInt(Habitacion::getCapacidadTotal)
                .sum();

        long ocupadas = residenteRepo.findAll().stream()
                .filter(r -> r.getHabitacionActual() != null)
                .count();

        return capacidadTotal == 0 ? 0 : (ocupadas * 100.0 / capacidadTotal);
    }

    public long totalPrescripcionesActivas() {
        return residenteRepo.findAllWithPrescripciones().stream()
                .flatMap(r -> r.getPrescripciones().stream())
                .filter(PrescripcionMedica::isActiva)
                .count();
    }

    /* ===== OCUPACIÓN ===== */

    public Map<String, Long> ocupacionHabitaciones() {
        long ocupadas = residenteRepo.findAll().stream()
                .filter(r -> r.getHabitacionActual() != null)
                .count();

        int capacidadTotal = habitacionRepo.findAll().stream()
                .mapToInt(Habitacion::getCapacidadTotal)
                .sum();

        long libres = Math.max(0, capacidadTotal - ocupadas);

        Map<String, Long> map = new LinkedHashMap<>();
        map.put("Ocupadas", ocupadas);
        map.put("Libres", libres);

        return map;
    }

    public Map<YearMonth, Long> evolucionResidentes() {
        return residenteRepo.findAll().stream()
                .filter(r -> r.getFechaIngreso() != null)
                .collect(Collectors.groupingBy(
                        r -> YearMonth.from(r.getFechaIngreso()),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    /* ===== SANITARIA ===== */

    public Map<String, Long> prescripcionesPorEstado() {
        long activas = residenteRepo.findAllWithPrescripciones().stream()
                .flatMap(r -> r.getPrescripciones().stream())
                .filter(PrescripcionMedica::isActiva)
                .count();

        long inactivas = residenteRepo.findAllWithPrescripciones().stream()
                .flatMap(r -> r.getPrescripciones().stream())
                .filter(p -> !p.isActiva())
                .count();

        Map<String, Long> map = new LinkedHashMap<>();
        map.put("Activas", activas);
        map.put("Inactivas", inactivas);

        return map;
    }

    /* ===== ACTIVIDADES ===== */

    public Map<String, Long> participacionPorActividad() {
        Map<String, Long> map = new LinkedHashMap<>();

        for (Object[] row : actividadRepo.contarInscripcionesActivasPorActividad()) {
            String nombreActividad = (String) row[0];
            Long total = (Long) row[1];
            map.put(nombreActividad, total);
        }

        return map;
    }

}
