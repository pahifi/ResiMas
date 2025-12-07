package com.residenciamayores.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * 
 * @author Pablo Hilario
 */


@Entity
@Table(name = "dieta_historial")
public class DietaHistorial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "residente_id")
    private Residente residente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDieta tipo;

    @Column(nullable = false)
    private LocalDate fechaInicio;

    private LocalDate fechaFin;

    @Column(nullable = false)
    private boolean activa = true;

    @Column(length = 500)
    private String observaciones;

    public DietaHistorial() {}

    public DietaHistorial(Residente residente, TipoDieta tipo, String observaciones) {
        this.residente = residente;
        this.tipo = tipo;
        this.observaciones = observaciones;
        this.fechaInicio = LocalDate.now();
        this.activa = true;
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

    public TipoDieta getTipo() {
        return tipo;
    }

    public void setTipo(TipoDieta tipo) {
        this.tipo = tipo;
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

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}
