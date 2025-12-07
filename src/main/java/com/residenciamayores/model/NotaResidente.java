package com.residenciamayores.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Nota o incidencia registrada para un residente.
 *
 * @author Pablo
 */

@Entity
@Table(name = "notas_residente")
public class NotaResidente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "residente_id")
    private Residente residente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_autor_id")
    private Usuario usuarioAutor;

    @Column(nullable = false, length = 1000)
    private String contenido;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    public NotaResidente() {
    }

    public NotaResidente(Residente residente, Usuario usuarioAutor, String contenido) {
        this.residente = residente;
        this.usuarioAutor = usuarioAutor;
        this.contenido = contenido;
    }

    // GETTERS
    public Long getId() {
        return id;
    }

    public Residente getResidente() {
        return residente;
    }

    public Usuario getUsuarioAutor() {
        return usuarioAutor;
    }

    public String getContenido() {
        return contenido;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}
