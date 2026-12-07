package com.example.operadora.dto;

public class RegistroSolicitudRequest {
    private String numero;
    private Integer idNuevoPlan;

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Integer getIdNuevoPlan() { return idNuevoPlan; }
    public void setIdNuevoPlan(Integer idNuevoPlan) { this.idNuevoPlan = idNuevoPlan; }
}
