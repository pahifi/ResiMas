package com.residenciamayores.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "residente_alergia")
public class ResidenteAlergia {

    @EmbeddedId
    private ResidenteAlergiaId id;

    @ManyToOne
    @MapsId("residenteId")              
    @JoinColumn(name = "residente_id")
    private Residente residente;

    @ManyToOne
    @MapsId("alergiaId")               
    @JoinColumn(name = "alergia_id")
    private Alergia alergia;

    @Column(length = 500)
    private String observaciones;

    private LocalDate fechaDeteccion;

    private String gravedad; 

    public ResidenteAlergia() {}

    public ResidenteAlergia(Residente residente, Alergia alergia) {
        this.residente = residente;
        this.alergia = alergia;
        
        this.id = new ResidenteAlergiaId(
                residente.getId(),
                alergia.getId()
        );
    }

    // GETTERS Y SETTERS

    public ResidenteAlergiaId getId() {
        return id;
    }

    public Residente getResidente() {
        return residente;
    }

    public void setResidente(Residente residente) {
        this.residente = residente;
    }

    public Alergia getAlergia() {
        return alergia;
    }

    public void setAlergia(Alergia alergia) {
        this.alergia = alergia;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public LocalDate getFechaDeteccion() {
        return fechaDeteccion;
    }

    public void setFechaDeteccion(LocalDate fechaDeteccion) {
        this.fechaDeteccion = fechaDeteccion;
    }

    public String getGravedad() {
        return gravedad;
    }

    public void setGravedad(String gravedad) {
        this.gravedad = gravedad;
    }
}

