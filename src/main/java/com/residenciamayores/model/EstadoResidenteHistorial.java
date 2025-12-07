package com.residenciamayores.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * @author Pablo Hilario
 */

@Entity
@Table(name = "estado_residente_historial")
public class EstadoResidenteHistorial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "residente_id", nullable = false)
    private Residente residente;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoResidente estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoResidente estadoNuevo;

    @Column(nullable = false)
    private LocalDateTime fechaCambio;

    @Column(length = 500)
    private String observaciones;

    @Column(nullable = false)
    private String usuarioAutor;  // más adelante puede ser una FK si quieres

    public EstadoResidenteHistorial() {
    }

    public EstadoResidenteHistorial(
            Residente residente,
            EstadoResidente estadoAnterior,
            EstadoResidente estadoNuevo,
            String usuarioAutor,
            String observaciones) {

        this.residente = residente;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.usuarioAutor = usuarioAutor;
        this.observaciones = observaciones;
        this.fechaCambio = LocalDateTime.now();
    }

    // GETTERS
    public Long getId() {
        return id;
    }

    public Residente getResidente() {
        return residente;
    }

    public EstadoResidente getEstadoAnterior() {
        return estadoAnterior;
    }

    public EstadoResidente getEstadoNuevo() {
        return estadoNuevo;
    }

    public LocalDateTime getFechaCambio() {
        return fechaCambio;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public String getUsuarioAutor() {
        return usuarioAutor;
    }
}
