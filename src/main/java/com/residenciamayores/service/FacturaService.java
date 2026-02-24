package com.residenciamayores.service;

import com.residenciamayores.model.*;
import com.residenciamayores.repository.*;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;

import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FacturaService {

    private final FacturaRepository facturaRepo = new FacturaRepository();
    private final LineaFacturaRepository lineaRepo = new LineaFacturaRepository();
    private final CatalogoGastoRepository catalogoRepo = new CatalogoGastoRepository();
    private final ResidenteRepository residenteRepo = new ResidenteRepository();

    // ================= CONSULTAS =================

    public List<Factura> obtenerFacturasPorResidente(Long residenteId) {
        return facturaRepo.findByResidente(residenteId);
    }

    public Factura obtenerFacturaConLineas(Long facturaId) {
        return facturaRepo.findByIdWithLineas(facturaId);
    }

    // ================= CREACIÓN =================

    public Factura crearFacturaBorrador(Long residenteId, LocalDate inicio, LocalDate fin) {

        if (inicio == null || fin == null) {
            throw new IllegalArgumentException("El periodo es obligatorio");
        }
        if (fin.isBefore(inicio)) {
            throw new IllegalArgumentException("El periodo fin no puede ser anterior al inicio");
        }

        Residente residente = residenteRepo.findById(residenteId);

        Factura f = new Factura();
        f.setResidente(residente);
        f.setFechaEmision(LocalDate.now());
        f.setPeriodoInicio(inicio);
        f.setPeriodoFin(fin);
        f.setEstado(EstadoFactura.BORRADOR);
        f.setTotal(BigDecimal.ZERO);

        return facturaRepo.save(f);
    }

    // ================= LÍNEAS =================

    public void añadirLinea(
            Long facturaId,
            Long catalogoGastoId,
            String concepto,
            BigDecimal cantidad,
            BigDecimal precioUnitario
    ) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor que 0");
        }
        if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }

        Factura factura = facturaRepo.findById(facturaId);
        if (factura.getEstado() != EstadoFactura.BORRADOR) {
            throw new IllegalStateException("La factura.jrxml ya está emitida");
        }

        CatalogoGasto cat = catalogoGastoId != null
                ? catalogoRepo.findById(catalogoGastoId)
                : null;

        LineaFactura linea = new LineaFactura();
        linea.setFactura(factura);
        linea.setCatalogoGasto(cat);
        linea.setConcepto(concepto != null && !concepto.isBlank()
                ? concepto
                : (cat != null ? cat.getDescripcion() : "Concepto"));
        linea.setCantidad(cantidad);
        linea.setPrecioUnitario(precioUnitario);
        linea.setImporteTotal(precioUnitario.multiply(cantidad));

        lineaRepo.save(linea);

        recalcularTotalFactura(facturaId);
    }

    public void eliminarLinea(Long facturaId, Long lineaId) {

        Factura factura = facturaRepo.findById(facturaId);
        if (factura.getEstado() != EstadoFactura.BORRADOR) {
            throw new IllegalStateException("La factura.jrxml ya está emitida");
        }

        LineaFactura linea = lineaRepo.findById(lineaId);
        if (linea != null) {
            lineaRepo.delete(linea);
        }

        recalcularTotalFactura(facturaId);
    }

    // ================= ESTADO =================

    public void emitirFactura(Long facturaId) {

        Factura factura = facturaRepo.findByIdWithLineas(facturaId);

        if (factura == null) {
            throw new IllegalStateException("Factura no encontrada");
        }

        if (factura.getEstado() != EstadoFactura.BORRADOR) {
            throw new IllegalStateException("La factura.jrxml ya está emitida");
        }

        if (factura.getLineas().isEmpty()) {
            throw new IllegalStateException("No se puede emitir una factura.jrxml sin gastos");
        }

        BigDecimal total = factura.getLineas().stream()
                .map(LineaFactura::getImporteTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        factura.setTotal(total);
        factura.setFechaEmision(LocalDate.now());
        factura.setEstado(EstadoFactura.EMITIDA);

        facturaRepo.save(factura);
    }


    // ================= CÁLCULOS =================

    private void recalcularTotalFactura(Long facturaId) {

        Factura factura = facturaRepo.findByIdWithLineas(facturaId);

        BigDecimal total = factura.getLineas().stream()
                .map(LineaFactura::getImporteTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        factura.setTotal(total);
        facturaRepo.save(factura);
    }

    public void eliminarFacturaBorrador(Long facturaId) {

        Factura factura = facturaRepo.findById(facturaId);

        if (factura == null) {
            throw new IllegalStateException("La factura.jrxml no existe");
        }

        if (factura.getEstado() != EstadoFactura.BORRADOR) {
            throw new IllegalStateException(
                    "Solo se pueden eliminar facturas en estado BORRADOR"
            );
        }

        facturaRepo.delete(factura);
    }

    public void exportarFacturaPdf(Long facturaId, File destino) {

        Factura factura = facturaRepo.findByIdWithLineas(facturaId);

        if (factura == null || factura.getEstado() != EstadoFactura.EMITIDA) {
            throw new IllegalStateException("Solo se pueden exportar facturas emitidas");
        }

        try {
            InputStream reportStream = getClass()
                    .getResourceAsStream("/reports/factura.jrxml");

            JasperReport report = JasperCompileManager.compileReport(reportStream);

            Map<String, Object> params = new HashMap<>();
            params.put("residenteNombre",
                    factura.getResidente().getNombre() + " " +
                            factura.getResidente().getApellidos());
            params.put("residenteDni", factura.getResidente().getDni());
            params.put("fechaEmision", factura.getFechaEmision().toString());
            params.put("periodo",
                    factura.getPeriodoInicio() + " - " + factura.getPeriodoFin());
            params.put("total", factura.getTotal().toString());
            params.put("numeroFactura", factura.getId().toString());


            JRBeanCollectionDataSource dataSource =
                    new JRBeanCollectionDataSource(factura.getLineas());

            JasperPrint print =
                    JasperFillManager.fillReport(report, params, dataSource);

            JasperExportManager.exportReportToPdfFile(
                    print,
                    destino.getAbsolutePath()
            );

        } catch (Exception e) {
            throw new RuntimeException("Error generando el PDF de la factura", e);
        }
    }



}
