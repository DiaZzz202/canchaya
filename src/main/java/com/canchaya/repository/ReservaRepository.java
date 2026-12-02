package com.canchaya.repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.canchaya.domain.Cancha;
import com.canchaya.domain.EstadoReserva;
import com.canchaya.domain.Reserva;
import com.canchaya.domain.Usuario;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    boolean existsByClaveSlot(String claveSlot);
    boolean existsByCancha(Cancha cancha);
    List<Reserva> findByClienteOrderByFechaDescHoraInicioDesc(Usuario cliente);
    List<Reserva> findAllByOrderByFechaDescHoraInicioDesc();
    List<Reserva> findByEstadoAndVenceAbonoEnBefore(EstadoReserva estado, LocalDateTime limite);
    List<Reserva> findByCanchaAndFechaAndEstadoIn(Cancha cancha, LocalDate fecha, Collection<EstadoReserva> estados);
}