package com.residenciamayores.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Pablo Hilario Clase entidad de residente
 */
@Entity
@Table(name = "residentes")
public class Residente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private String apellidos;

    @Column(nullable = false, unique = true)
    private String dni;

    private String telefono;
    private String direccion;

    private String personaContacto;
    private String telefonoContacto;

    private LocalDate fechaNacimiento;
    private LocalDate fechaIngreso;

    @Enumerated(EnumType.STRING)
    private EstadoResidente estado;

    private String gradoDependencia;

    private String tipoDieta;

    @Column(length = 1000)
    private String observaciones;

    @OneToMany(mappedBy = "residente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResidenteAlergia> alergias = new ArrayList();

    @ManyToOne
    @JoinColumn(name = "habitacion_actual_id")
    private Habitacion habitacionActual;

    @OneToMany(mappedBy = "residente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DietaHistorial> dietas = new ArrayList<>();

    @OneToMany(mappedBy = "residente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PrescripcionMedica> prescripciones = new ArrayList<>();

    @OneToMany(mappedBy = "residente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ActividadInscripcion> actividades = new ArrayList<>();

    @OneToMany(mappedBy = "residente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ApoyoResidente> apoyos = new ArrayList<>();

    @OneToMany(mappedBy = "residente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Factura> facturas = new ArrayList<>();

    @OneToMany(mappedBy = "residente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NotaResidente> notas = new ArrayList<>();

    @OneToMany(mappedBy = "residente", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EstadoResidenteHistorial> historialEstado = new ArrayList<>();

    // CONSTRUCTORES
    public Residente() {
    }

    public Residente(String nombre, String apellidos, String dni) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.dni = dni;
        this.estado = EstadoResidente.ACTIVO;
    }

    // GETTERS Y SETTERS
    public Long getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getPersonaContacto() {
        return personaContacto;
    }

    public void setPersonaContacto(String personaContacto) {
        this.personaContacto = personaContacto;
    }

    public String getTelefonoContacto() {
        return telefonoContacto;
    }

    public void setTelefonoContacto(String telefonoContacto) {
        this.telefonoContacto = telefonoContacto;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public EstadoResidente getEstado() {
        return estado;
    }

    public void setEstado(EstadoResidente estado) {
        this.estado = estado;
    }

    public String getGradoDependencia() {
        return gradoDependencia;
    }

    public void setGradoDependencia(String gradoDependencia) {
        this.gradoDependencia = gradoDependencia;
    }

    public String getTipoDieta() {
        return tipoDieta;
    }

    public void setTipoDieta(String tipoDieta) {
        this.tipoDieta = tipoDieta;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public List<ResidenteAlergia> getAlergias() {
        return alergias;
    }

    public void addAlergia(Alergia alergia, String observaciones, String gravedad) {
        ResidenteAlergia ra = new ResidenteAlergia(this, alergia);
        ra.setObservaciones(observaciones);
        ra.setGravedad(gravedad);
        ra.setFechaDeteccion(LocalDate.now());
        alergias.add(ra);
    }

    public void removeAlergia(Alergia alergia) {
        alergias.removeIf(ra -> ra.getAlergia().equals(alergia));
    }

    public Habitacion getHabitacionActual() {
        return habitacionActual;
    }

    public void setHabitacionActual(Habitacion habitacionActual) {
        this.habitacionActual = habitacionActual;
    }

    public List<DietaHistorial> getDietas() {
        return dietas;
    }

    public void addDieta(TipoDieta tipo, String observaciones) {
        DietaHistorial dh = new DietaHistorial(this, tipo, observaciones);

        // Desactivar la dieta anterior activa
        for (DietaHistorial d : dietas) {
            if (d.isActiva()) {
                d.setActiva(false);
                d.setFechaFin(LocalDate.now());
            }
        }

        dietas.add(dh);
    }

    public List<PrescripcionMedica> getPrescripciones() {
        return prescripciones;
    }

    public List<ActividadInscripcion> getActividades() {
        return actividades;
    }

    public List<ApoyoResidente> getApoyos() {
        return apoyos;
    }

    public List<Factura> getFacturas() {
        return facturas;
    }

    public List<NotaResidente> getNotas() {
        return notas;
    }

    public List<EstadoResidenteHistorial> getHistorialEstado() {
        return historialEstado;
    }
}
