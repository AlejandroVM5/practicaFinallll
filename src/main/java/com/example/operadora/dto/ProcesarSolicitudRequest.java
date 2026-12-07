package com.example.operadora.dto;

public class ProcesarSolicitudRequest {
    private String accion; // APROBAR o RECHAZAR

    public String getAccion() { return accion; }
    public void setAccion(String accion) { this.accion = accion; }
}
