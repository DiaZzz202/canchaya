package com.canchaya.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.canchaya.domain.Bitacora;
import com.canchaya.repository.BitacoraRepository;

@Service
public class BitacoraService {

    private final BitacoraRepository repo;

    public BitacoraService(BitacoraRepository repo) {
        this.repo = repo;
    }

    public void registrar(String usuario, String accion, String detalle, String resultado) {
        Bitacora b = new Bitacora();
        b.setUsuarioCorreo(usuario == null || usuario.isBlank() ? "anónimo" : usuario);
        b.setAccion(accion);
        b.setDetalle(detalle != null && detalle.length() > 250 ? detalle.substring(0, 250) : detalle);
        b.setResultado(resultado);
        b.setCreadoEn(LocalDateTime.now());
        repo.save(b);
    }

    public List<Bitacora> ultimas(String filtro) {
        List<Bitacora> todas = repo.findTop300ByOrderByCreadoEnDesc();
        if (filtro == null || filtro.isBlank()) return todas;
        String f = filtro.trim().toLowerCase();
        return todas.stream().filter(b ->
                contiene(b.getUsuarioCorreo(), f) || contiene(b.getAccion(), f)
                || contiene(b.getDetalle(), f) || contiene(b.getResultado(), f)).toList();
    }

    private boolean contiene(String texto, String f) {
        return texto != null && texto.toLowerCase().contains(f);
    }
}