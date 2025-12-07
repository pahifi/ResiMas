package com.residenciamayores.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Catálogo de conceptos facturables (estancias, servicios, etc.).
 *
 * @author Pablo Hilario
 */

@Entity
@Table(name = "catalogo_gastos")
public class CatalogoGasto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String codigo;   

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoGasto tipo;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal precioBase; 

    private boolean activo = true;

    
    //CONSTRUCTORES
    
    public CatalogoGasto() {
    }

    public CatalogoGasto(String codigo, String descripcion, TipoGasto tipo, BigDecimal precioBase) {
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.tipo = tipo;
        this.precioBase = precioBase;
        this.activo = true;
    }

    // GETTERS y SETTERS

    public Long getId() {
        return id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public TipoGasto getTipo() {
        return tipo;
    }

    public void setTipo(TipoGasto tipo) {
        this.tipo = tipo;
    }

    public BigDecimal getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(BigDecimal precioBase) {
        this.precioBase = precioBase;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
