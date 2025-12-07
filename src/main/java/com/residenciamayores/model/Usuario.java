package com.residenciamayores.model;

import jakarta.persistence.*;

/**
 * @author Pablo
 */
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String passwordCodificada;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RolUsuario rol;

    public Usuario() {
    }

    public Usuario(String username, String passwordHash, RolUsuario rol) {
        this.username = username;
        this.passwordCodificada = passwordHash;
        this.rol = rol;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordCodificada() {
        return passwordCodificada;
    }

    public void setPasswordCodificada(String passwordCodificada) {
        this.passwordCodificada = passwordCodificada;
    }

    public RolUsuario getRol() {
        return rol;
    }

    public void setRol(RolUsuario rol) {
        this.rol = rol;
    }
}
