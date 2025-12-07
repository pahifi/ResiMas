package com.residenciamayores.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Apoyo concreto asignado a un residente (con fechas, notas, etc.).
 * Combina un Residente con un Apoyo del catálogo.
 * @author Pablo
 */

@Entity
@Table(name = "apoyos_residente")
public class ApoyoResidente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    
    @ManyToOne
    @JoinColumn(name = "residente_id", nullable = false)
    private Residente residente;

    
    @ManyToOne
    @JoinColumn(name = "apoyo_id", nullable = false)
    private Apoyo apoyo;

    private LocalDate fechaInicio;
    private LocalDate fechaFin;

    @Column(length = 200)
    private String intensidad;

    @Column(length = 500)
    private String observaciones;

    //  CONSTRUCTORES 
    public ApoyoResidente() {
    }

    public ApoyoResidente(Residente residente, Apoyo apoyo) {
        this.residente = residente;
        this.apoyo = apoyo;
    }

    // GETTERS y SETTERS

    public Long getId() {
        return id;
    }

    public Residente getResidente() {
        return residente;
    }

    public void setResidente(Residente residente) {
        this.residente = residente;
    }

    public Apoyo getApoyo() {
        return apoyo;
    }

    public void setApoyo(Apoyo apoyo) {
        this.apoyo = apoyo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public String getIntensidad() {
        return intensidad;
    }

    public void setIntensidad(String intensidad) {
        this.intensidad = intensidad;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
