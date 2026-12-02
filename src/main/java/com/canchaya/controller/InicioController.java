package com.canchaya.controller;

import java.time.LocalDate;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.canchaya.domain.Rol;
import com.canchaya.domain.Usuario;
import com.canchaya.repository.UsuarioRepository;
import com.canchaya.service.CanchaService;

@Controller
public class InicioController {

    private final UsuarioRepository usuarios;
    private final CanchaService canchas;

    public InicioController(UsuarioRepository usuarios, CanchaService canchas) {
        this.usuarios = usuarios;
        this.canchas = canchas;
    }

    @GetMapping("/")
    public String landing() {
        return "landing";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/inicio")
    public String inicio(Authentication auth, Model model) {
        Usuario u = usuarios.findByCorreo(auth.getName()).orElseThrow();
        boolean reservaRapida = u.getRol() == Rol.CLIENTE || u.getRol() == Rol.RECEPCIONISTA;
        model.addAttribute("reservaRapida", reservaRapida);
        model.addAttribute("canchas", canchas.activas());
        model.addAttribute("hoy", LocalDate.now());
        return "inicio";
    }
}