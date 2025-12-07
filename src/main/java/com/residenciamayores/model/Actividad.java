package com.residenciamayores.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author Pablo Hilario
 */

@Entity
@Table(name = "actividades")
public class Actividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    private String monitor;

    @Column(length = 500)
    private String descripcion;

    // Relación con inscripciones
    @OneToMany(mappedBy = "actividad", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ActividadInscripcion> inscripciones = new ArrayList<>();

    public Actividad() {}

    public Actividad(String nombre) {
        this.nombre = nombre;
    }

    // Getters y Setters

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getMonitor() {
        return monitor;
    }

    public void setMonitor(String monitor) {
        this.monitor = monitor;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<ActividadInscripcion> getInscripciones() {
        return inscripciones;
    }
}

