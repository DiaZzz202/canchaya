package com.canchaya.domain;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "tarifa")
public class Tarifa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cancha_id")
    private Cancha cancha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Franja franja;

    @Column(name = "valor_hora", nullable = false)
    private long valorHora;

    @Column(name = "vigente_desde", nullable = false)
    private LocalDateTime vigenteDesde;

    @Column(name = "vigente_hasta")
    private LocalDateTime vigenteHasta;

    public Long getId() { return id; }
    public Cancha getCancha() { return cancha; }
    public void setCancha(Cancha cancha) { this.cancha = cancha; }
    public Franja getFranja() { return franja; }
    public void setFranja(Franja franja) { this.franja = franja; }
    public long getValorHora() { return valorHora; }
    public void setValorHora(long valorHora) { this.valorHora = valorHora; }
    public LocalDateTime getVigenteDesde() { return vigenteDesde; }
    public void setVigenteDesde(LocalDateTime vigenteDesde) { this.vigenteDesde = vigenteDesde; }
    public LocalDateTime getVigenteHasta() { return vigenteHasta; }
    public void setVigenteHasta(LocalDateTime vigenteHasta) { this.vigenteHasta = vigenteHasta; }
}