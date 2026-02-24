package com.residenciamayores.service;

import com.residenciamayores.model.*;
import com.residenciamayores.repository.HabitacionRepository;
import com.residenciamayores.repository.MovimientoHabitacionRepository;
import com.residenciamayores.repository.ResidenteRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class HabitacionService {

    private final HabitacionRepository habitacionRepo = new HabitacionRepository();
    private final ResidenteRepository residenteRepo = new ResidenteRepository();
    private final MovimientoHabitacionRepository movimientoRepo = new MovimientoHabitacionRepository();

    public List<Habitacion> obtenerTodas() {
        return habitacionRepo.findAll();
    }

    public Habitacion obtenerPorIdConResidentes(Long id) {
        return habitacionRepo.findByIdWithResidentes(id);
    }

    public List<Habitacion> filtrar(Integer numero, Integer planta, TipoHabitacion tipo, EstadoHabitacion estado) {
        return habitacionRepo.filtrar(numero, planta, tipo, estado);
    }

    public String formatoOcupacion(Long habitacionId) {
        Habitacion h = habitacionRepo.findByIdWithResidentes(habitacionId);
        int ocup = (h.getResidentesActuales() == null) ? 0 : h.getResidentesActuales().size();
        return ocup + " / " + h.getCapacidadTotal();
    }

    public String resumenResidentes(Long habitacionId) {
        Habitacion h = habitacionRepo.findByIdWithResidentes(habitacionId);
        if (h.getResidentesActuales() == null || h.getResidentesActuales().isEmpty()) return "—";

        return h.getResidentesActuales().stream()
                .map(r -> r.getNombre() + " " + r.getApellidos())
                .collect(Collectors.joining(", "));
    }


    public void recalcularEstadosSiProcede(List<Habitacion> habitaciones) {
        for (Habitacion h : habitaciones) {
            if (h.getEstado() == EstadoHabitacion.FUERA_DE_SERVICIO) continue;

            Habitacion full = habitacionRepo.findByIdWithResidentes(h.getId());
            int ocup = (full.getResidentesActuales() == null) ? 0 : full.getResidentesActuales().size();

            EstadoHabitacion nuevo = (ocup >= full.getCapacidadTotal())
                    ? EstadoHabitacion.LLENA
                    : EstadoHabitacion.DISPONIBLE;

            if (nuevo != full.getEstado()) {
                full.setEstado(nuevo);
                habitacionRepo.saveOrUpdate(full);
            }
        }
    }

    public Residente obtenerResidentePorId(Long id) {
        return residenteRepo.findById(id);
    }


    public List<Residente> obtenerResidentesSinHabitacion() {
        return residenteRepo.findSinHabitacion();
    }


    public void asignarResidenteAHabitacion(Long habitacionId, Long residenteId, LocalDate fechaEntrada, String motivo) {

        Habitacion habitacion = habitacionRepo.findByIdWithResidentes(habitacionId);
        if (habitacion == null) throw new IllegalArgumentException("Habitación no encontrada");

        if (habitacion.getEstado() == EstadoHabitacion.FUERA_DE_SERVICIO) {
            throw new IllegalStateException("La habitación está FUERA DE SERVICIO");
        }

        Residente residente = residenteRepo.findById(residenteId);
        if (residente == null) throw new IllegalArgumentException("Residente no encontrado");


        if (residente.getHabitacionActual() != null) {
            throw new IllegalStateException("El residente ya tiene habitación asignada");
        }

        int ocup = (habitacion.getResidentesActuales() == null) ? 0 : habitacion.getResidentesActuales().size();
        if (ocup >= habitacion.getCapacidadTotal()) {
            throw new IllegalStateException("La habitación ya está completa");
        }

        // Movimiento entrada
        MovimientoHabitacion mov = new MovimientoHabitacion();
        mov.setResidente(residente);
        mov.setHabitacion(habitacion);
        mov.setFechaEntrada(Objects.requireNonNullElse(fechaEntrada, LocalDate.now()));
        mov.setMotivo(motivo);

        // Persistir
        movimientoRepo.save(mov);

        // Actualizar residente
        residente.setHabitacionActual(habitacion);
        residenteRepo.saveOrUpdate(residente);

        // Recalcular estado habitación
        Habitacion recargada = habitacionRepo.findByIdWithResidentes(habitacionId);
        int ocup2 = (recargada.getResidentesActuales() == null) ? 0 : recargada.getResidentesActuales().size();

        if (recargada.getEstado() != EstadoHabitacion.FUERA_DE_SERVICIO) {
            recargada.setEstado(ocup2 >= recargada.getCapacidadTotal() ? EstadoHabitacion.LLENA : EstadoHabitacion.DISPONIBLE);
            habitacionRepo.saveOrUpdate(recargada);
        }
    }

    public void cambiarResidenteDeHabitacion(
            Long residenteId,
            Long nuevaHabitacionId,
            String motivo
    ) {

        Residente residente = residenteRepo.findById(residenteId);
        if (residente == null) {
            throw new IllegalArgumentException("Residente no encontrado");
        }

        Habitacion anterior = residente.getHabitacionActual();

        Habitacion nueva = habitacionRepo.findByIdWithResidentes(nuevaHabitacionId);
        if (nueva == null) {
            throw new IllegalArgumentException("Habitación no encontrada");
        }

        if (nueva.getEstado() == EstadoHabitacion.FUERA_DE_SERVICIO) {
            throw new IllegalStateException("La habitación está fuera de servicio");
        }

        int ocup = (nueva.getResidentesActuales() == null)
                ? 0
                : nueva.getResidentesActuales().size();

        if (ocup >= nueva.getCapacidadTotal()) {
            throw new IllegalStateException("La habitación ya está completa");
        }

        // cerrar movimiento actual
        MovimientoHabitacion activo =
                movimientoRepo.findMovimientoActivoPorResidente(residenteId);

        if (activo != null && activo.getFechaSalida() == null) {
            movimientoRepo.cerrarMovimiento(activo, LocalDate.now());
        }


        // crear nuevo movimiento
        movimientoRepo.crearMovimiento(
                residente,
                nueva,
                LocalDate.now(),
                motivo
        );

        // actualizar residente
        residente.setHabitacionActual(nueva);
        residenteRepo.saveOrUpdate(residente);

        // recalcular estados
        if (anterior != null) {
            recalcularEstadosSiProcede(List.of(anterior, nueva));
        } else {
            recalcularEstadosSiProcede(List.of(nueva));
        }
    }


    public void quitarResidenteDeHabitacion(
            Long residenteId,
            String motivo
    ) {

        Residente residente = residenteRepo.findById(residenteId);
        if (residente == null) {
            throw new IllegalArgumentException("Residente no encontrado");
        }

        if (residente.getHabitacionActual() == null) {
            return; // nada que hacer
        }

        Habitacion anterior = residente.getHabitacionActual();

        MovimientoHabitacion activo =
                movimientoRepo.findMovimientoActivoPorResidente(residenteId);

        if (activo != null && activo.getFechaSalida() == null) {
            movimientoRepo.cerrarMovimiento(activo, LocalDate.now());
        }


        residente.setHabitacionActual(null);
        residenteRepo.saveOrUpdate(residente);

        recalcularEstadosSiProcede(List.of(anterior));
    }

    public List<Habitacion> obtenerHabitacionesDisponiblesParaCambio(Long excluirHabitacionId) {

        List<Habitacion> todas = habitacionRepo.findAll();

        return todas.stream()
                .filter(h -> h.getEstado() != EstadoHabitacion.FUERA_DE_SERVICIO)
                .filter(h -> excluirHabitacionId == null || !h.getId().equals(excluirHabitacionId))
                .filter(h -> {
                    Habitacion full = habitacionRepo.findByIdWithResidentes(h.getId());
                    int ocup = (full.getResidentesActuales() == null)
                            ? 0
                            : full.getResidentesActuales().size();
                    return ocup < full.getCapacidadTotal();
                })
                .toList();
    }

    public boolean estaOcupada(Long habitacionId) {
        Habitacion h = habitacionRepo.findByIdWithResidentes(habitacionId);
        return h.getResidentesActuales() != null && !h.getResidentesActuales().isEmpty();
    }


}
