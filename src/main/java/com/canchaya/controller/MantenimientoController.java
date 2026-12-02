package com.canchaya.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.canchaya.service.BloqueoService;
import com.canchaya.service.CanchaService;

@Controller
public class MantenimientoController {

    private final BloqueoService bloqueos;
    private final CanchaService canchas;

    public MantenimientoController(BloqueoService bloqueos, CanchaService canchas) {
        this.bloqueos = bloqueos;
        this.canchas = canchas;
    }

    @GetMapping("/mantenimiento")
    public String ver(Model model) {
        model.addAttribute("canchas", canchas.activas());
        model.addAttribute("bloqueos", bloqueos.vigentes());
        model.addAttribute("hoy", LocalDate.now());
        return "mantenimiento";
    }

    @PostMapping("/mantenimiento")
    public String bloquear(@RequestParam Long canchaId,
                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                           @RequestParam int desde, @RequestParam int hasta,
                           @RequestParam String motivo,
                           Authentication auth, RedirectAttributes ra) {
        try {
            int n = bloqueos.bloquear(canchaId, fecha, desde, hasta, motivo, auth.getName());
            ra.addFlashAttribute("ok", n + " horario(s) bloqueado(s) por mantenimiento.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mantenimiento";
    }

    @PostMapping("/mantenimiento/{id}/quitar")
    public String quitar(@PathVariable Long id, RedirectAttributes ra) {
        try {
            bloqueos.quitar(id);
            ra.addFlashAttribute("ok", "Bloqueo quitado. El horario vuelve a estar disponible.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/mantenimiento";
    }
}