package com.residenciamayores.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

/**
 * Representa la clave primaria compuesta de la tabla residente_alergia:
 * (residente_id, alergia_id)
 */

@Embeddable
public class ResidenteAlergiaId implements Serializable {

    private Long residenteId;
    private Long alergiaId;

    public ResidenteAlergiaId() {}

    public ResidenteAlergiaId(Long residenteId, Long alergiaId) {
        this.residenteId = residenteId;
        this.alergiaId = alergiaId;
    }

    public Long getResidenteId() {
        return residenteId;
    }

    public void setResidenteId(Long residenteId) {
        this.residenteId = residenteId;
    }

    public Long getAlergiaId() {
        return alergiaId;
    }

    public void setAlergiaId(Long alergiaId) {
        this.alergiaId = alergiaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ResidenteAlergiaId)) return false;
        ResidenteAlergiaId that = (ResidenteAlergiaId) o;
        return Objects.equals(residenteId, that.residenteId)
                && Objects.equals(alergiaId, that.alergiaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(residenteId, alergiaId);
    }
}
