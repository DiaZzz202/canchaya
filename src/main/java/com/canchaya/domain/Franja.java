package com.canchaya.domain;

public enum Franja {
    SEMANA_DIA("Lunes a viernes · Día", "Día"),
    SEMANA_NOCHE("Lunes a viernes · Noche", "Noche"),
    FINDE_DIA("Sábado y domingo · Día", "Fin de semana · Día"),
    FINDE_NOCHE("Sábado y domingo · Noche", "Fin de semana · Noche");

    private final String etiqueta;
    private final String corta;

    Franja(String etiqueta, String corta) {
        this.etiqueta = etiqueta;
        this.corta = corta;
    }

    public String getEtiqueta() { return etiqueta; }
    public String getCorta() { return corta; }
}