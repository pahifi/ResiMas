package com.residenciamayores.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Catálogo de tipos concretos de apoyo
 * @author Pablo Hilario
 */

@Entity
@Table(name = "apoyos")
public class Apoyo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;         

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoApoyo tipo;

    @Column(length = 500)
    private String descripcion;

   
    @OneToMany(mappedBy = "apoyo")
    private List<ApoyoResidente> residentes = new ArrayList<>();

    
    //CONSTRUCTORES
    
    public Apoyo() {
    }

    public Apoyo(String nombre, TipoApoyo tipo) {
        this.nombre = nombre;
        this.tipo = tipo;
    }

    // GETTERS y SETTERS

    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public TipoApoyo getTipo() {
        return tipo;
    }

    public void setTipo(TipoApoyo tipo) {
        this.tipo = tipo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<ApoyoResidente> getResidentes() {
        return residentes;
    }
}
