package com.canchaya.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "cancha")
public class Cancha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoCancha tipo;

    @Column(name = "hora_apertura", nullable = false)
    private int horaApertura;

    @Column(name = "hora_cierre", nullable = false)
    private int horaCierre;

    @Column(nullable = false)
    private boolean activa = true;

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public TipoCancha getTipo() { return tipo; }
    public void setTipo(TipoCancha tipo) { this.tipo = tipo; }
    public int getHoraApertura() { return horaApertura; }
    public void setHoraApertura(int horaApertura) { this.horaApertura = horaApertura; }
    public int getHoraCierre() { return horaCierre; }
    public void setHoraCierre(int horaCierre) { this.horaCierre = horaCierre; }
    public boolean isActiva() { return activa; }
    public void setActiva(boolean activa) { this.activa = activa; }
}