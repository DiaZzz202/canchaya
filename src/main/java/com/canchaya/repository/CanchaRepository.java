package com.canchaya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.canchaya.domain.Cancha;

public interface CanchaRepository extends JpaRepository<Cancha, Long> {
    boolean existsByNombreIgnoreCase(String nombre);
    List<Cancha> findAllByOrderByNombreAsc();
    List<Cancha> findByActivaTrueOrderByNombreAsc();
}