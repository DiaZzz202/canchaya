package com.canchaya.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.canchaya.domain.Bitacora;

public interface BitacoraRepository extends JpaRepository<Bitacora, Long> {
    List<Bitacora> findTop300ByOrderByCreadoEnDesc();
}