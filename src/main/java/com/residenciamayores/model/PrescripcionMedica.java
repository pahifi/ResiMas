package com.residenciamayores.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Prescripción médica asociada a un residente.
 * @author Pablo Hilario
 */
@Entity
@Table(name = "prescripciones_medicas")
public class PrescripcionMedica {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Residente al que pertenece esta prescripción
    @ManyToOne
    @JoinColumn(name = "residente_id", nullable = false)
    private Residente residente;

    @Column(nullable = false)
    private LocalDate fecha;

    private String medico;           

    @Column(length = 500)
    private String diagnostico;

    @Column(length = 1000)
    private String observaciones;

    private boolean activa = true;   // Para marcar prescripciones ya caducadas o sustituidas

    @OneToMany(mappedBy = "prescripcion", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MedicacionPrescrita> medicaciones = new ArrayList<>();

    
    //CONSTRUCTORES
    
    public PrescripcionMedica() {
    }

    public PrescripcionMedica(Residente residente, LocalDate fecha) {
        this.residente = residente;
        this.fecha = fecha;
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

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getMedico() {
        return medico;
    }

    public void setMedico(String medico) {
        this.medico = medico;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public List<MedicacionPrescrita> getMedicaciones() {
        return medicaciones;
    }
}

