package com.example.operadora.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class LineaServicioId implements Serializable {

    @Column(name = "idLinea")
    private Integer idLinea;

    @Column(name = "idServicio")
    private Integer idServicio;

    public LineaServicioId() {}

    public LineaServicioId(Integer idLinea, Integer idServicio) {
        this.idLinea = idLinea;
        this.idServicio = idServicio;
    }

    public Integer getIdLinea() { return idLinea; }
    public void setIdLinea(Integer idLinea) { this.idLinea = idLinea; }

    public Integer getIdServicio() { return idServicio; }
    public void setIdServicio(Integer idServicio) { this.idServicio = idServicio; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LineaServicioId that)) return false;
        return Objects.equals(idLinea, that.idLinea) && Objects.equals(idServicio, that.idServicio);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idLinea, idServicio);
    }
}
