package com.canchaya.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.canchaya.domain.Bloqueo;
import com.canchaya.domain.Cancha;
import com.canchaya.domain.EstadoReserva;
import com.canchaya.domain.Reserva;
import com.canchaya.repository.BloqueoRepository;
import com.canchaya.repository.CanchaRepository;
import com.canchaya.repository.ReservaRepository;

@Service
public class BloqueoService {

    private final BloqueoRepository bloqueos;
    private final CanchaRepository canchas;
    private final ReservaRepository reservas;

    public BloqueoService(BloqueoRepository bloqueos, CanchaRepository canchas, ReservaRepository reservas) {
        this.bloqueos = bloqueos;
        this.canchas = canchas;
        this.reservas = reservas;
    }

    @Transactional
    public int bloquear(Long canchaId, LocalDate fecha, int desde, int hasta, String motivo, String actor) {
        if (fecha == null || fecha.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Elige una fecha de hoy en adelante.");
        if (motivo == null || motivo.isBlank())
            throw new IllegalArgumentException("Escribe el motivo del mantenimiento.");
        Cancha c = canchas.findById(canchaId)
                .orElseThrow(() -> new IllegalArgumentException("La cancha no existe."));
        if (desde >= hasta)
            throw new IllegalArgumentException("La hora de inicio debe ser anterior a la hora final.");
        if (desde < c.getHoraApertura() || hasta > c.getHoraCierre())
            throw new IllegalArgumentException("El rango debe estar dentro del horario de la cancha ("
                    + c.getHoraApertura() + ":00 a " + c.getHoraCierre() + ":00).");
        Set<Integer> ocupadas = reservas
                .findByCanchaAndFechaAndEstadoIn(c, fecha, List.of(EstadoReserva.PENDIENTE_ABONO, EstadoReserva.CONFIRMADA))
                .stream().map(Reserva::getHoraInicio).collect(Collectors.toSet());
        for (int h = desde; h < hasta; h++) {
            if (ocupadas.contains(h))
                throw new IllegalArgumentException(String.format(
                        "A las %02d:00 hay una reserva activa. Cancélala primero para poder bloquear ese horario.", h));
        }
        int creados = 0;
        for (int h = desde; h < hasta; h++) {
            if (!bloqueos.existsByCanchaAndFechaAndHoraInicio(c, fecha, h)) {
                Bloqueo b = new Bloqueo();
                b.setCancha(c);
                b.setFecha(fecha);
                b.setHoraInicio(h);
                b.setMotivo(motivo.trim());
                b.setCreadoPor(actor);
                b.setCreadoEn(LocalDateTime.now());
                bloqueos.save(b);
                creados++;
            }
        }
        return creados;
    }

    @Transactional
    public void quitar(Long id) {
        Bloqueo b = bloqueos.findById(id).orElseThrow(() -> new IllegalArgumentException("El bloqueo no existe."));
        bloqueos.delete(b);
    }

    public List<Bloqueo> vigentes() {
        return bloqueos.findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(LocalDate.now());
    }
}