package com.canchaya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.canchaya.domain.Pago;
import com.canchaya.domain.Reserva;

public interface PagoRepository extends JpaRepository<Pago, Long> {
    List<Pago> findByReserva(Reserva reserva);
}