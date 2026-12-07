package com.example.operadora.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "linea_servicio")
public class LineaServicio {

    @EmbeddedId
    private LineaServicioId id;

    @ManyToOne
    @MapsId("idLinea")
    @JoinColumn(name = "idLinea")
    private Linea linea;

    @ManyToOne
    @MapsId("idServicio")
    @JoinColumn(name = "idServicio")
    private ServicioAdicional servicio;

    @Column(name = "fechaContratacion", nullable = false)
    private LocalDate fechaContratacion;

    @Column(name = "fechaVencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "precioContratado", nullable = false)
    private BigDecimal precioContratado;

    public LineaServicioId getId() { return id; }
    public void setId(LineaServicioId id) { this.id = id; }

    public Linea getLinea() { return linea; }
    public void setLinea(Linea linea) { this.linea = linea; }

    public ServicioAdicional getServicio() { return servicio; }
    public void setServicio(ServicioAdicional servicio) { this.servicio = servicio; }

    public LocalDate getFechaContratacion() { return fechaContratacion; }
    public void setFechaContratacion(LocalDate fechaContratacion) { this.fechaContratacion = fechaContratacion; }

    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public BigDecimal getPrecioContratado() { return precioContratado; }
    public void setPrecioContratado(BigDecimal precioContratado) { this.precioContratado = precioContratado; }
}
