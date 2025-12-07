package com.residenciamayores.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * 
 * @author Pablo Hilario
 */

@Entity
@Table(name = "medicaciones")
public class Medicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;            

    @Column(length = 500)
    private String descripcion;       

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ViaAdministracion via;    

    @Column(precision = 10, scale = 2)
    private BigDecimal precioUnidad;  

    private boolean requiereReceta;   

    //CONSTRUCTORES
    
    public Medicacion() {
    }

    public Medicacion(String nombre, ViaAdministracion via) {
        this.nombre = nombre;
        this.via = via;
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

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public ViaAdministracion getVia() {
        return via;
    }

    public void setVia(ViaAdministracion via) {
        this.via = via;
    }

    public BigDecimal getPrecioUnidad() {
        return precioUnidad;
    }

    public void setPrecioUnidad(BigDecimal precioUnidad) {
        this.precioUnidad = precioUnidad;
    }

    public boolean isRequiereReceta() {
        return requiereReceta;
    }

    public void setRequiereReceta(boolean requiereReceta) {
        this.requiereReceta = requiereReceta;
    }
}

