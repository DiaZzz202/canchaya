package com.canchaya.controller;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.canchaya.domain.Cancha;
import com.canchaya.domain.Franja;
import com.canchaya.domain.Rol;
import com.canchaya.domain.TipoCancha;
import com.canchaya.domain.Usuario;
import com.canchaya.repository.UsuarioRepository;
import com.canchaya.service.CanchaService;
import com.canchaya.service.ReservaService;

@Controller
public class CanchaController {

    private final CanchaService service;
    private final ReservaService reservaService;
    private final UsuarioRepository usuarios;

    public CanchaController(CanchaService service, ReservaService reservaService, UsuarioRepository usuarios) {
        this.service = service;
        this.reservaService = reservaService;
        this.usuarios = usuarios;
    }

    @GetMapping("/canchas")
    public String canchas(@RequestParam(required = false) Long canchaId,
                          @RequestParam(required = false) Franja franja,
                          Model model) {
        List<Map<String, Object>> filas = new ArrayList<>();
        for (Cancha c : service.todas()) {
            Map<String, Object> f = new HashMap<>();
            f.put("cancha", c);
            f.put("sd", service.valorVigente(c, Franja.SEMANA_DIA));
            f.put("sn", service.valorVigente(c, Franja.SEMANA_NOCHE));
            f.put("fd", service.valorVigente(c, Franja.FINDE_DIA));
            f.put("fn", service.valorVigente(c, Franja.FINDE_NOCHE));
            filas.add(f);
        }
        model.addAttribute("filas", filas);
        model.addAttribute("canchas", service.todas());
        model.addAttribute("tipos", TipoCancha.values());
        model.addAttribute("franjas", Franja.values());
        model.addAttribute("canchaSel", canchaId);
        model.addAttribute("franjaSel", franja);
        return "canchas";
    }

    @PostMapping("/canchas")
    public String crear(@RequestParam String nombre, @RequestParam TipoCancha tipo,
                        @RequestParam int apertura, @RequestParam int cierre, RedirectAttributes ra) {
        try {
            service.crear(nombre, tipo, apertura, cierre);
            ra.addFlashAttribute("ok", "Cancha registrada.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/canchas";
    }

    @PostMapping("/canchas/{id}/estado")
    public String estado(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.cambiarEstado(id);
            ra.addFlashAttribute("ok", "Estado actualizado.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/canchas";
    }

    @PostMapping("/canchas/{id}/eliminar")
    public String eliminar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.eliminar(id);
            ra.addFlashAttribute("ok", "Cancha eliminada.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/canchas";
    }

    @PostMapping("/canchas/tarifa")
    public String tarifa(@RequestParam Long canchaId, @RequestParam Franja franja,
                         @RequestParam long valor, RedirectAttributes ra) {
        Franja siguiente = franja;
        try {
            service.definirTarifa(canchaId, franja, valor);
            Franja[] todas = Franja.values();
            siguiente = todas[(franja.ordinal() + 1) % todas.length];
            ra.addFlashAttribute("ok", "Tarifa guardada. Ahora puedes definir la siguiente jornada.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/canchas?canchaId=" + canchaId + "&franja=" + siguiente.name();
    }

    @GetMapping("/disponibilidad")
    public String disponibilidad(@RequestParam(required = false) Long canchaId,
                                 @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                 Authentication auth, Model model) {
        reservaService.liberarVencidas();
        Usuario u = usuarios.findByCorreo(auth.getName()).orElseThrow();
        List<Cancha> activas = service.activas();
        LocalDate dia = (fecha != null) ? fecha : LocalDate.now();
        Cancha elegida = null;
        for (Cancha c : activas) {
            if (canchaId != null && c.getId().equals(canchaId)) elegida = c;
        }
        if (elegida == null && !activas.isEmpty()) elegida = activas.get(0);

        boolean eligeCliente = u.getRol() == Rol.RECEPCIONISTA;
        boolean puedeReservar = eligeCliente || u.getRol() == Rol.CLIENTE;
        List<Usuario> clientes = eligeCliente
                ? usuarios.findByRolAndActivoTrueOrderByNombreAsc(Rol.CLIENTE) : List.of();

        String texto = dia.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM yyyy", Locale.forLanguageTag("es-CO")));
        texto = texto.substring(0, 1).toUpperCase() + texto.substring(1);
        boolean finde = dia.getDayOfWeek() == DayOfWeek.SATURDAY || dia.getDayOfWeek() == DayOfWeek.SUNDAY;

        model.addAttribute("canchas", activas);
        model.addAttribute("canchaId", elegida != null ? elegida.getId() : null);
        model.addAttribute("fecha", dia);
        model.addAttribute("hoy", LocalDate.now());
        model.addAttribute("fechaTexto", texto);
        model.addAttribute("tipoDia", finde ? "Tarifa de fin de semana" : "Tarifa entre semana");
        model.addAttribute("slots", elegida != null ? service.disponibilidad(elegida, dia) : List.of());
        model.addAttribute("puedeReservar", puedeReservar);
        model.addAttribute("eligeCliente", eligeCliente);
        model.addAttribute("clientes", clientes);
        return "disponibilidad";
    }
}