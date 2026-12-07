package com.example.operadora.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "consumo")
public class Consumo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idConsumo")
    private Integer idConsumo;

    @ManyToOne
    @JoinColumn(name = "idLinea", nullable = false)
    private Linea linea;

    @Column(name = "mes", nullable = false)
    private Integer mes;

    @Column(name = "anio", nullable = false)
    private Integer anio;

    @Column(name = "gbConsumidos", nullable = false)
    private BigDecimal gbConsumidos;

    public Integer getIdConsumo() { return idConsumo; }
    public void setIdConsumo(Integer idConsumo) { this.idConsumo = idConsumo; }

    public Linea getLinea() { return linea; }
    public void setLinea(Linea linea) { this.linea = linea; }

    public Integer getMes() { return mes; }
    public void setMes(Integer mes) { this.mes = mes; }

    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }

    public BigDecimal getGbConsumidos() { return gbConsumidos; }
    public void setGbConsumidos(BigDecimal gbConsumidos) { this.gbConsumidos = gbConsumidos; }
}
