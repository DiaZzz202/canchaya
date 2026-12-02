package com.canchaya.config;

import java.util.List;

import com.canchaya.domain.Rol;

public class MenuItem {

    private final String titulo;
    private final String url;
    private final String icono;
    private final String descripcion;

    public MenuItem(String titulo, String url, String icono, String descripcion) {
        this.titulo = titulo;
        this.url = url;
        this.icono = icono;
        this.descripcion = descripcion;
    }

    public String getTitulo() { return titulo; }
    public String getUrl() { return url; }
    public String getIcono() { return icono; }
    public String getDescripcion() { return descripcion; }

    public static List<MenuItem> paraRol(Rol rol) {
        MenuItem bitacora = new MenuItem("Bitácora", "/bitacora", "&#128220;", "Revisa quién hizo qué y cuándo");
        return switch (rol) {
            case ADMINISTRADOR -> List.of(
                new MenuItem("Canchas y tarifas", "/canchas", "&#127967;", "Crea, elimina y tarifa tus canchas"),
                new MenuItem("Todas las reservas", "/reservas", "&#127903;", "Supervisa y cancela las reservas"),
                new MenuItem("Consultar horarios", "/disponibilidad", "&#128197;", "Mira qué horarios están libres u ocupados"),
                bitacora);
            case RECEPCIONISTA -> List.of(
                new MenuItem("Reservar cancha", "/disponibilidad", "&#128197;", "Reserva un horario a nombre de un cliente"),
                new MenuItem("Reservas y saldos", "/reservas", "&#127903;", "Registra el saldo recibido y cancela reservas"));
            case CLIENTE -> List.of(
                new MenuItem("Reservar cancha", "/disponibilidad", "&#128197;", "Elige fecha y horario para jugar"),
                new MenuItem("Mis reservas", "/reservas", "&#127903;", "Tus reservas, abonos y saldos"));
            case MANTENIMIENTO -> List.of(
                new MenuItem("Bloquear horarios", "/mantenimiento", "&#128295;", "Cierra una cancha por mantenimiento"),
                new MenuItem("Agenda de canchas", "/disponibilidad", "&#128197;", "Consulta los horarios de cada cancha"));
            case AUDITOR -> List.of(bitacora);
        };
    }
}