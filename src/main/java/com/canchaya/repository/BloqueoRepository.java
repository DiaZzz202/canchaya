package com.canchaya.repository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.canchaya.domain.Bloqueo;
import com.canchaya.domain.Cancha;

public interface BloqueoRepository extends JpaRepository<Bloqueo, Long> {
    boolean existsByCanchaAndFechaAndHoraInicio(Cancha cancha, LocalDate fecha, int horaInicio);
    List<Bloqueo> findByCanchaAndFecha(Cancha cancha, LocalDate fecha);
    List<Bloqueo> findByFechaGreaterThanEqualOrderByFechaAscHoraInicioAsc(LocalDate fecha);
}