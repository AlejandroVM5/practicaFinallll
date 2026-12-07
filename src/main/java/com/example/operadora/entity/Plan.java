package com.example.operadora.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "plan")
public class Plan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idPlan")
    private Integer idPlan;

    @Column(name = "nombre", nullable = false, length = 50)
    private String nombre;

    @Column(name = "precioMensual", nullable = false)
    private BigDecimal precioMensual;

    @Column(name = "gbIncluidos", nullable = false)
    private Integer gbIncluidos;

    @Column(name = "minutosIncluidos", nullable = false)
    private Integer minutosIncluidos;

    @Column(name = "smsIncluidos", nullable = false)
    private Integer smsIncluidos;

    public Integer getIdPlan() { return idPlan; }
    public void setIdPlan(Integer idPlan) { this.idPlan = idPlan; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public BigDecimal getPrecioMensual() { return precioMensual; }
    public void setPrecioMensual(BigDecimal precioMensual) { this.precioMensual = precioMensual; }

    public Integer getGbIncluidos() { return gbIncluidos; }
    public void setGbIncluidos(Integer gbIncluidos) { this.gbIncluidos = gbIncluidos; }

    public Integer getMinutosIncluidos() { return minutosIncluidos; }
    public void setMinutosIncluidos(Integer minutosIncluidos) { this.minutosIncluidos = minutosIncluidos; }

    public Integer getSmsIncluidos() { return smsIncluidos; }
    public void setSmsIncluidos(Integer smsIncluidos) { this.smsIncluidos = smsIncluidos; }
}
