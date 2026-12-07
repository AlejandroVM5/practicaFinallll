package com.example.operadora.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "solicitud_cambio_plan")
public class SolicitudCambioPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idSolicitud")
    private Integer idSolicitud;

    @ManyToOne
    @JoinColumn(name = "idLinea", nullable = false)
    private Linea linea;

    @ManyToOne
    @JoinColumn(name = "idPlanActual", nullable = false)
    private Plan planActual;

    @ManyToOne
    @JoinColumn(name = "idNuevoPlan", nullable = false)
    private Plan nuevoPlan;

    @Column(name = "fechaSolicitud", nullable = false)
    private LocalDateTime fechaSolicitud;

    @Column(name = "fechaProcesamiento")
    private LocalDateTime fechaProcesamiento;

    @Column(name = "estado", nullable = false, length = 20)
    private String estado;

    public Integer getIdSolicitud() { return idSolicitud; }
    public void setIdSolicitud(Integer idSolicitud) { this.idSolicitud = idSolicitud; }

    public Linea getLinea() { return linea; }
    public void setLinea(Linea linea) { this.linea = linea; }

    public Plan getPlanActual() { return planActual; }
    public void setPlanActual(Plan planActual) { this.planActual = planActual; }

    public Plan getNuevoPlan() { return nuevoPlan; }
    public void setNuevoPlan(Plan nuevoPlan) { this.nuevoPlan = nuevoPlan; }

    public LocalDateTime getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(LocalDateTime fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public LocalDateTime getFechaProcesamiento() { return fechaProcesamiento; }
    public void setFechaProcesamiento(LocalDateTime fechaProcesamiento) { this.fechaProcesamiento = fechaProcesamiento; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
