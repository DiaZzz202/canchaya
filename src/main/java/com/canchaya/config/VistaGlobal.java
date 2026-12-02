package com.canchaya.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.canchaya.repository.UsuarioRepository;

@ControllerAdvice
public class VistaGlobal {

    private final UsuarioRepository usuarios;

    public VistaGlobal(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @ModelAttribute
    public void datos(Authentication auth, Model model) {
        if (auth == null || auth instanceof AnonymousAuthenticationToken) return;
        usuarios.findByCorreo(auth.getName()).ifPresent(u -> {
            model.addAttribute("usuarioNombre", u.getNombre());
            model.addAttribute("usuarioRol", u.getRol().getEtiqueta());
            model.addAttribute("menu", MenuItem.paraRol(u.getRol()));
        });
    }
}