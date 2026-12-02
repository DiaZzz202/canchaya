package com.canchaya.domain;

public enum Rol {
    ADMINISTRADOR("Administrador"),
    RECEPCIONISTA("Recepcionista"),
    CLIENTE("Cliente"),
    MANTENIMIENTO("Mantenimiento"),
    AUDITOR("Auditor");

    private final String etiqueta;

    Rol(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }
}