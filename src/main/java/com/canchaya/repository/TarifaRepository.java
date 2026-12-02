package com.canchaya.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.canchaya.domain.Cancha;
import com.canchaya.domain.Franja;
import com.canchaya.domain.Tarifa;

public interface TarifaRepository extends JpaRepository<Tarifa, Long> {
    Optional<Tarifa> findFirstByCanchaAndFranjaAndVigenteHastaIsNull(Cancha cancha, Franja franja);
    void deleteByCancha(Cancha cancha);
}