package com.residenciamayores.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Factura emitida a un residente en un periodo determinado.
 *
 * @author Pablo
 */

@Entity
@Table(name = "facturas")
public class Factura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Residente al que pertenece la factura.jrxml
    @ManyToOne
    @JoinColumn(name = "residente_id", nullable = false)
    private Residente residente;

    @Column(nullable = false)
    private LocalDate fechaEmision;

    private LocalDate periodoInicio;
    private LocalDate periodoFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoFactura estado = EstadoFactura.BORRADOR;

    @Column(precision = 12, scale = 2)
    private BigDecimal total;  

    @OneToMany(mappedBy = "factura", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<LineaFactura> lineas = new ArrayList<>();

    
    //  CONSTRUCTORES
        
    public Factura() {
    }

    public Factura(Residente residente, LocalDate fechaEmision) {
        this.residente = residente;
        this.fechaEmision = fechaEmision;
        this.estado = EstadoFactura.BORRADOR;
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

    public LocalDate getFechaEmision() {
        return fechaEmision;
    }

    public void setFechaEmision(LocalDate fechaEmision) {
        this.fechaEmision = fechaEmision;
    }

    public LocalDate getPeriodoInicio() {
        return periodoInicio;
    }

    public void setPeriodoInicio(LocalDate periodoInicio) {
        this.periodoInicio = periodoInicio;
    }

    public LocalDate getPeriodoFin() {
        return periodoFin;
    }

    public void setPeriodoFin(LocalDate periodoFin) {
        this.periodoFin = periodoFin;
    }

    public EstadoFactura getEstado() {
        return estado;
    }

    public void setEstado(EstadoFactura estado) {
        this.estado = estado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public List<LineaFactura> getLineas() {
        return lineas;
    }

    public void addLinea(LineaFactura linea) {
        lineas.add(linea);
        linea.setFactura(this);
    }
}
