package com.residenciamayores.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Línea de factura.jrxml: un concepto facturado con cantidad y precio unitario
 *
 * @author Pablo
 */

@Entity
@Table(name = "lineas_factura")
public class LineaFactura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    
    @ManyToOne
    @JoinColumn(name = "factura_id", nullable = false)
    private Factura factura;

   
    @ManyToOne
    @JoinColumn(name = "catalogo_gasto_id")
    private CatalogoGasto catalogoGasto;

    @Column(nullable = false, length = 200)
    private String concepto;   

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal precioUnitario;

    @Column(precision = 10, scale = 2, nullable = false)
    private BigDecimal cantidad;

    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal importeTotal;

    
    //  CONSTRUCTORES
    
    public LineaFactura() {
    }

    public LineaFactura(CatalogoGasto catalogoGasto, String concepto,
                        BigDecimal precioUnitario, BigDecimal cantidad) {
        this.catalogoGasto = catalogoGasto;
        this.concepto = concepto;
        this.precioUnitario = precioUnitario;
        this.cantidad = cantidad;
        this.importeTotal = precioUnitario.multiply(cantidad);
    }

    // GETTERS y SETTERS

    public Long getId() {
        return id;
    }

    public Factura getFactura() {
        return factura;
    }

    public void setFactura(Factura factura) {
        this.factura = factura;
    }

    public CatalogoGasto getCatalogoGasto() {
        return catalogoGasto;
    }

    public void setCatalogoGasto(CatalogoGasto catalogoGasto) {
        this.catalogoGasto = catalogoGasto;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public BigDecimal getPrecioUnitario() {
        return precioUnitario;
    }

    public void setPrecioUnitario(BigDecimal precioUnitario) {
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal getCantidad() {
        return cantidad;
    }

    public void setCantidad(BigDecimal cantidad) {
        this.cantidad = cantidad;
    }

    public BigDecimal getImporteTotal() {
        return importeTotal;
    }

    public void setImporteTotal(BigDecimal importeTotal) {
        this.importeTotal = importeTotal;
    }
}
