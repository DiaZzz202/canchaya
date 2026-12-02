package com.canchaya.controller;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.canchaya.domain.Rol;
import com.canchaya.domain.Usuario;
import com.canchaya.repository.UsuarioRepository;

@Controller
public class RegistroController {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;

    public RegistroController(UsuarioRepository usuarios, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.encoder = encoder;
    }

    @GetMapping("/registro")
    public String formulario() {
        return "registro";
    }

    @PostMapping("/registro")
    public String crear(@RequestParam String nombre, @RequestParam String correo,
                        @RequestParam String telefono, @RequestParam String clave,
                        @RequestParam(defaultValue = "false") boolean acepto,
                        Model model, RedirectAttributes ra) {
        String correoLimpio = correo.trim().toLowerCase();
        String error = null;
        if (nombre.isBlank()) {
            error = "El nombre es obligatorio.";
        } else if (!correoLimpio.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            error = "El correo no es válido.";
        } else if (!telefono.matches("\\d{10}")) {
            error = "El teléfono debe tener 10 dígitos.";
        } else if (clave.length() < 8 || !clave.matches(".*[A-Za-z].*") || !clave.matches(".*\\d.*")) {
            error = "La contraseña debe tener mínimo 8 caracteres, con al menos una letra y un número.";
        } else if (!acepto) {
            error = "Debes aceptar el tratamiento de tus datos personales.";
        } else if (usuarios.existsByCorreo(correoLimpio)) {
            error = "Ya existe una cuenta con ese correo.";
        }
        if (error != null) {
            model.addAttribute("error", error);
            model.addAttribute("nombre", nombre);
            model.addAttribute("correo", correo);
            model.addAttribute("telefono", telefono);
            return "registro";
        }
        Usuario u = new Usuario(nombre.trim(), correoLimpio, encoder.encode(clave), Rol.CLIENTE);
        u.setTelefono(telefono);
        usuarios.save(u);
        ra.addFlashAttribute("ok", "Cuenta creada. Ya puedes iniciar sesión.");
        return "redirect:/login";
    }
}
