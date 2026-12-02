package com.canchaya.domain;

public enum TipoCancha {
    FUTBOL_5("Fútbol 5"),
    FUTBOL_7("Fútbol 7"),
    FUTBOL_11("Fútbol 11");

    private final String etiqueta;

    TipoCancha(String etiqueta) { this.etiqueta = etiqueta; }

    public String getEtiqueta() { return etiqueta; }
}