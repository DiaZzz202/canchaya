package com.canchaya.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.canchaya.domain.Cancha;
import com.canchaya.domain.EstadoReserva;
import com.canchaya.domain.Pago;
import com.canchaya.domain.Reserva;
import com.canchaya.domain.Rol;
import com.canchaya.domain.TipoPago;
import com.canchaya.domain.Usuario;
import com.canchaya.repository.CanchaRepository;
import com.canchaya.repository.PagoRepository;
import com.canchaya.repository.ReservaRepository;

@Service
public class ReservaService {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("EEE d MMM yyyy", Locale.forLanguageTag("es-CO"));
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final ReservaRepository reservas;
    private final PagoRepository pagos;
    private final CanchaRepository canchas;
    private final CanchaService canchaService;

    public ReservaService(ReservaRepository reservas, PagoRepository pagos,
                          CanchaRepository canchas, CanchaService canchaService) {
        this.reservas = reservas;
        this.pagos = pagos;
        this.canchas = canchas;
        this.canchaService = canchaService;
    }

    @Transactional
    public void liberarVencidas() {
        List<Reserva> vencidas = reservas.findByEstadoAndVenceAbonoEnBefore(
                EstadoReserva.PENDIENTE_ABONO, LocalDateTime.now());
        for (Reserva r : vencidas) {
            r.setEstado(EstadoReserva.LIBERADA);
            r.setClaveSlot(null);
            reservas.save(r);
        }
    }

    @Transactional
    public Reserva crear(Long canchaId, LocalDate fecha, int hora, Usuario cliente) {
        if (fecha == null)
            throw new IllegalArgumentException("Elige una fecha.");
        Cancha c = canchas.findById(canchaId).filter(Cancha::isActiva)
                .orElseThrow(() -> new IllegalArgumentException("La cancha no está disponible."));
        if (hora < c.getHoraApertura() || hora >= c.getHoraCierre())
            throw new IllegalArgumentException("Ese horario está fuera del horario de la cancha.");
        if (canchaService.estaBloqueado(c, fecha, hora))
            throw new IllegalArgumentException("Ese horario está en mantenimiento.");
        LocalDateTime ahora = LocalDateTime.now();
        if (fecha.isBefore(ahora.toLocalDate())
                || (fecha.isEqual(ahora.toLocalDate()) && hora <= ahora.getHour()))
            throw new IllegalArgumentException("No se puede reservar un horario que ya pasó.");
        long valor = canchaService.valorNumerico(c, CanchaService.franjaPara(fecha, hora))
                .orElseThrow(() -> new IllegalArgumentException("Esa cancha no tiene tarifa para ese horario."));
        String clave = c.getId() + "|" + fecha + "|" + hora;
        if (reservas.existsByClaveSlot(clave))
            throw new IllegalArgumentException("Ese horario ya está reservado.");
        Reserva r = new Reserva();
        r.setCancha(c);
        r.setCliente(cliente);
        r.setFecha(fecha);
        r.setHoraInicio(hora);
        r.setEstado(EstadoReserva.PENDIENTE_ABONO);
        r.setValorTotal(valor);
        r.setCreadaEn(ahora);
        r.setVenceAbonoEn(ahora.plusHours(2));
        r.setClaveSlot(clave);
        try {
            return reservas.saveAndFlush(r);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("Ese horario acaba de ser reservado por otra persona.");
        }
    }

    @Transactional
    public void abonar(Long id, long valor, Usuario actor) {
        if (actor.getRol() != Rol.CLIENTE)
            throw new IllegalArgumentException("El abono lo paga el cliente desde su cuenta.");
        Reserva r = buscar(id);
        verificarAcceso(r, actor);
        if (r.getEstado() == EstadoReserva.LIBERADA)
            throw new IllegalArgumentException("La reserva venció porque el abono no llegó a tiempo.");
        if (r.getEstado() != EstadoReserva.PENDIENTE_ABONO)
            throw new IllegalArgumentException("Esta reserva ya no está pendiente de abono.");
        long minimo = minimoAbono(r);
        if (valor < minimo)
            throw new IllegalArgumentException("El abono mínimo es " + CanchaService.dinero(minimo) + " (30 %).");
        if (valor > r.getValorTotal())
            throw new IllegalArgumentException("El abono no puede superar el valor de la reserva.");
        registrarPago(r, TipoPago.ABONO, valor, actor);
        r.setEstado(EstadoReserva.CONFIRMADA);
        r.setVenceAbonoEn(null);
        reservas.save(r);
    }

    @Transactional
    public void pagarSaldo(Long id, Usuario actor) {
        if (actor.getRol() != Rol.RECEPCIONISTA)
            throw new IllegalArgumentException("Solo la recepción registra el saldo recibido en la cancha.");
        Reserva r = buscar(id);
        if (r.getEstado() != EstadoReserva.CONFIRMADA)
            throw new IllegalArgumentException("Solo se registra el saldo de una reserva confirmada.");
        long saldo = r.getValorTotal() - totalPagado(r);
        if (saldo <= 0)
            throw new IllegalArgumentException("La reserva ya está pagada completamente.");
        registrarPago(r, TipoPago.SALDO, saldo, actor);
    }

    @Transactional
    public void cancelar(Long id, Usuario actor) {
        Reserva r = buscar(id);
        verificarAcceso(r, actor);
        if (r.getEstado() != EstadoReserva.PENDIENTE_ABONO && r.getEstado() != EstadoReserva.CONFIRMADA)
            throw new IllegalArgumentException("Esta reserva ya no se puede cancelar.");
        r.setEstado(EstadoReserva.CANCELADA);
        r.setClaveSlot(null);
        reservas.save(r);
    }

    public List<ReservaVista> listar(Usuario actor) {
        List<Reserva> lista = actor.getRol() == Rol.CLIENTE
                ? reservas.findByClienteOrderByFechaDescHoraInicioDesc(actor)
                : reservas.findAllByOrderByFechaDescHoraInicioDesc();
        List<ReservaVista> vistas = new ArrayList<>();
        for (Reserva r : lista) vistas.add(vista(r, actor));
        return vistas;
    }

    private Reserva buscar(Long id) {
        return reservas.findById(id).orElseThrow(() -> new IllegalArgumentException("La reserva no existe."));
    }

    private void verificarAcceso(Reserva r, Usuario actor) {
        if (actor.getRol() == Rol.CLIENTE && !r.getCliente().getId().equals(actor.getId()))
            throw new IllegalArgumentException("Esa reserva no es tuya.");
    }

    private long minimoAbono(Reserva r) {
        return (r.getValorTotal() * 30 + 99) / 100;
    }

    private long totalPagado(Reserva r) {
        return pagos.findByReserva(r).stream().mapToLong(Pago::getValor).sum();
    }

    private void registrarPago(Reserva r, TipoPago tipo, long valor, Usuario actor) {
        Pago p = new Pago();
        p.setReserva(r);
        p.setTipo(tipo);
        p.setValor(valor);
        p.setRegistradoPor(actor.getCorreo());
        p.setCreadoEn(LocalDateTime.now());
        pagos.save(p);
    }

    private String textoEstado(EstadoReserva e) {
        return switch (e) {
            case PENDIENTE_ABONO -> "Pendiente de abono";
            case CONFIRMADA -> "Confirmada";
            case JUGADA -> "Jugada";
            case CANCELADA -> "Cancelada";
            case LIBERADA -> "Liberada";
        };
    }

    private ReservaVista vista(Reserva r, Usuario actor) {
        long pagado = totalPagado(r);
        long saldo = r.getValorTotal() - pagado;
        boolean activa = r.getEstado() == EstadoReserva.PENDIENTE_ABONO || r.getEstado() == EstadoReserva.CONFIRMADA;
        boolean esCliente = actor.getRol() == Rol.CLIENTE;
        ReservaVista v = new ReservaVista();
        v.id = r.getId();
        v.cancha = r.getCancha().getNombre();
        v.cliente = r.getCliente().getNombre();
        v.fecha = r.getFecha().format(FORMATO_FECHA);
        v.horario = String.format("%02d:00 - %02d:00", r.getHoraInicio(), r.getHoraInicio() + 1);
        v.estado = r.getEstado().name();
        v.estadoTexto = textoEstado(r.getEstado());
        v.total = CanchaService.dinero(r.getValorTotal());
        v.totalNumero = r.getValorTotal();
        v.pagado = CanchaService.dinero(pagado);
        v.saldo = CanchaService.dinero(Math.max(saldo, 0));
        v.minimoNumero = minimoAbono(r);
        v.minimoTexto = CanchaService.dinero(v.minimoNumero);
        if (r.getEstado() == EstadoReserva.PENDIENTE_ABONO && r.getVenceAbonoEn() != null) {
            String hora = r.getVenceAbonoEn().format(FORMATO_HORA);
            v.vence = esCliente ? "Paga el abono antes de las " + hora : "El cliente debe abonar antes de las " + hora;
        }
        v.puedeAbonar = r.getEstado() == EstadoReserva.PENDIENTE_ABONO && esCliente;
        v.puedePagarSaldo = r.getEstado() == EstadoReserva.CONFIRMADA && saldo > 0 && actor.getRol() == Rol.RECEPCIONISTA;
        v.puedeCancelar = activa;
        v.pagada = r.getEstado() == EstadoReserva.CONFIRMADA && saldo <= 0;
        return v;
    }
}