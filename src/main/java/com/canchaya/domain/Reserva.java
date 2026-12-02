package com.canchaya.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "cancha_id")
    private Cancha cancha;

    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    private Usuario cliente;

    @Column(nullable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false)
    private int horaInicio;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoReserva estado;

    @Column(name = "valor_total", nullable = false)
    private long valorTotal;

    @Column(name = "creada_en", nullable = false)
    private LocalDateTime creadaEn;

    @Column(name = "vence_abono_en")
    private LocalDateTime venceAbonoEn;

    @Column(name = "clave_slot", unique = true, length = 60)
    private String claveSlot;

    public Long getId() { return id; }
    public Cancha getCancha() { return cancha; }
    public void setCancha(Cancha cancha) { this.cancha = cancha; }
    public Usuario getCliente() { return cliente; }
    public void setCliente(Usuario cliente) { this.cliente = cliente; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public int getHoraInicio() { return horaInicio; }
    public void setHoraInicio(int horaInicio) { this.horaInicio = horaInicio; }
    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
    public long getValorTotal() { return valorTotal; }
    public void setValorTotal(long valorTotal) { this.valorTotal = valorTotal; }
    public LocalDateTime getCreadaEn() { return creadaEn; }
    public void setCreadaEn(LocalDateTime creadaEn) { this.creadaEn = creadaEn; }
    public LocalDateTime getVenceAbonoEn() { return venceAbonoEn; }
    public void setVenceAbonoEn(LocalDateTime venceAbonoEn) { this.venceAbonoEn = venceAbonoEn; }
    public String getClaveSlot() { return claveSlot; }
    public void setClaveSlot(String claveSlot) { this.claveSlot = claveSlot; }
}