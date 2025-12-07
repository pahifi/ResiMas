package com.residenciamayores.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Línea de prescripción: una medicación concreta, con dosis y frecuencia,
 * asociada a una prescripción médica.
 * @author Pablo Hilario
 */
@Entity
@Table(name = "medicaciones_prescritas")
public class MedicacionPrescrita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    
    @ManyToOne
    @JoinColumn(name = "prescripcion_id", nullable = false)
    private PrescripcionMedica prescripcion;

    
    @ManyToOne
    @JoinColumn(name = "medicacion_id", nullable = false)
    private Medicacion medicacion;

    
    @Column(nullable = false)
    private String dosis;               

    @Column(nullable = false)
    private String frecuencia;         

    private LocalDate fechaInicio;
    private LocalDate fechaFin;         

    private boolean facturable;         

    @Column(length = 500)
    private String indicaciones;        

    public MedicacionPrescrita() {
    }

    public MedicacionPrescrita(PrescripcionMedica prescripcion, Medicacion medicacion) {
        this.prescripcion = prescripcion;
        this.medicacion = medicacion;
    }

    // GETTERS y SETTERS

    public Long getId() {
        return id;
    }

    public PrescripcionMedica getPrescripcion() {
        return prescripcion;
    }

    public void setPrescripcion(PrescripcionMedica prescripcion) {
        this.prescripcion = prescripcion;
    }

    public Medicacion getMedicacion() {
        return medicacion;
    }

    public void setMedicacion(Medicacion medicacion) {
        this.medicacion = medicacion;
    }

    public String getDosis() {
        return dosis;
    }

    public void setDosis(String dosis) {
        this.dosis = dosis;
    }

    public String getFrecuencia() {
        return frecuencia;
    }

    public void setFrecuencia(String frecuencia) {
        this.frecuencia = frecuencia;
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

    public boolean isFacturable() {
        return facturable;
    }

    public void setFacturable(boolean facturable) {
        this.facturable = facturable;
    }

    public String getIndicaciones() {
        return indicaciones;
    }

    public void setIndicaciones(String indicaciones) {
        this.indicaciones = indicaciones;
    }
}
