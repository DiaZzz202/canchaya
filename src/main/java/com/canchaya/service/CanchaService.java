package com.canchaya.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.canchaya.domain.Bloqueo;
import com.canchaya.domain.Cancha;
import com.canchaya.domain.EstadoReserva;
import com.canchaya.domain.Franja;
import com.canchaya.domain.Reserva;
import com.canchaya.domain.Tarifa;
import com.canchaya.domain.TipoCancha;
import com.canchaya.repository.BloqueoRepository;
import com.canchaya.repository.CanchaRepository;
import com.canchaya.repository.ReservaRepository;
import com.canchaya.repository.TarifaRepository;

@Service
public class CanchaService {

    private final CanchaRepository canchas;
    private final TarifaRepository tarifas;
    private final ReservaRepository reservas;
    private final BloqueoRepository bloqueos;

    public CanchaService(CanchaRepository canchas, TarifaRepository tarifas,
                         ReservaRepository reservas, BloqueoRepository bloqueos) {
        this.canchas = canchas;
        this.tarifas = tarifas;
        this.reservas = reservas;
        this.bloqueos = bloqueos;
    }

    public static String dinero(long valor) {
        return String.format(Locale.forLanguageTag("es-CO"), "$%,d", valor);
    }

    public static Franja franjaPara(LocalDate fecha, int hora) {
        boolean finde = fecha.getDayOfWeek() == DayOfWeek.SATURDAY || fecha.getDayOfWeek() == DayOfWeek.SUNDAY;
        boolean dia = hora < 18;
        if (finde) return dia ? Franja.FINDE_DIA : Franja.FINDE_NOCHE;
        return dia ? Franja.SEMANA_DIA : Franja.SEMANA_NOCHE;
    }

    public List<Cancha> todas() { return canchas.findAllByOrderByNombreAsc(); }

    public List<Cancha> activas() { return canchas.findByActivaTrueOrderByNombreAsc(); }

    public boolean estaBloqueado(Cancha c, LocalDate fecha, int hora) {
        return bloqueos.existsByCanchaAndFechaAndHoraInicio(c, fecha, hora);
    }

    @Transactional
    public void crear(String nombre, TipoCancha tipo, int apertura, int cierre) {
        if (nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("El nombre es obligatorio.");
        if (apertura < 0 || cierre > 24 || apertura >= cierre)
            throw new IllegalArgumentException("La hora de apertura debe ser anterior a la de cierre.");
        if (canchas.existsByNombreIgnoreCase(nombre.trim()))
            throw new IllegalArgumentException("Ya existe una cancha con ese nombre.");
        Cancha c = new Cancha();
        c.setNombre(nombre.trim());
        c.setTipo(tipo);
        c.setHoraApertura(apertura);
        c.setHoraCierre(cierre);
        canchas.save(c);
    }

    @Transactional
    public void cambiarEstado(Long id) {
        Cancha c = canchas.findById(id).orElseThrow(() -> new IllegalArgumentException("La cancha no existe."));
        c.setActiva(!c.isActiva());
        canchas.save(c);
    }

    @Transactional
    public void eliminar(Long id) {
        Cancha c = canchas.findById(id).orElseThrow(() -> new IllegalArgumentException("La cancha no existe."));
        if (reservas.existsByCancha(c)) {
            if (c.isActiva())
                throw new IllegalArgumentException("No se puede eliminar: la cancha tiene reservas en su historial. Desactívala para que nadie más pueda reservarla.");
            throw new IllegalArgumentException("Esta cancha ya está desactivada. No se puede eliminar porque conserva el historial de reservas y pagos, pero ya nadie puede reservarla.");
        }
        List<Bloqueo> propios = bloqueos.findAll().stream()
                .filter(b -> b.getCancha().getId().equals(c.getId())).toList();
        bloqueos.deleteAll(propios);
        tarifas.deleteByCancha(c);
        canchas.delete(c);
    }

    @Transactional
    public void definirTarifa(Long canchaId, Franja franja, long valor) {
        if (valor <= 0)
            throw new IllegalArgumentException("El valor debe ser mayor que cero.");
        Cancha c = canchas.findById(canchaId).orElseThrow(() -> new IllegalArgumentException("La cancha no existe."));
        LocalDateTime ahora = LocalDateTime.now();
        tarifas.findFirstByCanchaAndFranjaAndVigenteHastaIsNull(c, franja).ifPresent(t -> {
            t.setVigenteHasta(ahora);
            tarifas.save(t);
        });
        Tarifa nueva = new Tarifa();
        nueva.setCancha(c);
        nueva.setFranja(franja);
        nueva.setValorHora(valor);
        nueva.setVigenteDesde(ahora);
        tarifas.save(nueva);
    }

    public Optional<Long> valorNumerico(Cancha c, Franja f) {
        return tarifas.findFirstByCanchaAndFranjaAndVigenteHastaIsNull(c, f).map(Tarifa::getValorHora);
    }

    public String valorVigente(Cancha c, Franja f) {
        return valorNumerico(c, f).map(CanchaService::dinero).orElse("Sin tarifa");
    }

    public List<Map<String, Object>> disponibilidad(Cancha c, LocalDate fecha) {
        LocalDateTime ahora = LocalDateTime.now();
        Set<Integer> ocupadas = reservas
                .findByCanchaAndFechaAndEstadoIn(c, fecha, List.of(EstadoReserva.PENDIENTE_ABONO, EstadoReserva.CONFIRMADA))
                .stream().map(Reserva::getHoraInicio).collect(Collectors.toSet());
        Set<Integer> bloqueadas = bloqueos.findByCanchaAndFecha(c, fecha)
                .stream().map(Bloqueo::getHoraInicio).collect(Collectors.toSet());
        List<Map<String, Object>> lista = new ArrayList<>();
        for (int h = c.getHoraApertura(); h < c.getHoraCierre(); h++) {
            boolean pasada = fecha.isBefore(ahora.toLocalDate())
                    || (fecha.isEqual(ahora.toLocalDate()) && h <= ahora.getHour());
            Franja f = franjaPara(fecha, h);
            Optional<Long> valor = valorNumerico(c, f);
            String estado;
            String clase;
            if (pasada) {
                estado = "PASADA";
                clase = "slot-pasada";
            } else if (bloqueadas.contains(h)) {
                estado = "MANTENIMIENTO";
                clase = "slot-bloqueada";
            } else if (ocupadas.contains(h)) {
                estado = "OCUPADA";
                clase = "slot-ocupada";
            } else if (valor.isEmpty()) {
                estado = "SIN TARIFA";
                clase = "slot-pasada";
            } else {
                estado = "LIBRE";
                clase = "slot-libre";
            }
            Map<String, Object> fila = new HashMap<>();
            fila.put("hora", h);
            fila.put("horario", String.format("%02d:00 - %02d:00", h, h + 1));
            fila.put("estado", estado);
            fila.put("clase", clase);
            fila.put("franja", f.getCorta());
            fila.put("valor", valor.map(CanchaService::dinero).orElse("—"));
            fila.put("reservable", estado.equals("LIBRE"));
            lista.add(fila);
        }
        return lista;
    }
}