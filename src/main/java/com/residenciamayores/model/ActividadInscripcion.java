package com.residenciamayores.model;

import jakarta.persistence.*;
import java.time.LocalDate;


/**
 * 
 * @author Pablo Hilario
 */


@Entity
@Table(name = "actividades_inscripciones")
public class ActividadInscripcion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "residente_id", nullable = false)
    private Residente residente;

    @ManyToOne
    @JoinColumn(name = "actividad_id", nullable = false)
    private Actividad actividad;

    // Datos opcionales
    private LocalDate fechaInscripcion;

    private LocalDate fechaFin;

    @Column(nullable = false)
    private boolean activa = true;

    @Column(length = 500)
    private String notas;

    public ActividadInscripcion() {}

    public ActividadInscripcion(Residente residente, Actividad actividad) {
        this.residente = residente;
        this.actividad = actividad;
        this.fechaInscripcion = LocalDate.now();
        this.activa = true;
    }

    // Getters y Setters

    public Long getId() {
        return id;
    }

    public Residente getResidente() {
        return residente;
    }

    public void setResidente(Residente residente) {
        this.residente = residente;
    }

    public Actividad getActividad() {
        return actividad;
    }

    public void setActividad(Actividad actividad) {
        this.actividad = actividad;
    }

    public LocalDate getFechaInscripcion() {
        return fechaInscripcion;
    }

    public void setFechaInscripcion(LocalDate fechaInscripcion) {
        this.fechaInscripcion = fechaInscripcion;
    }

    public LocalDate getFechaFin() {return fechaFin;}

    public void setFechaFin(LocalDate fechaFin) {this.fechaFin = fechaFin;}

    public boolean isActiva() {return activa;}

    public void setActiva(boolean activa) {this.activa = activa;}

    public String getNotas() {
        return notas;
    }

    public void setNotas(String notas) {
        this.notas = notas;
    }
}
