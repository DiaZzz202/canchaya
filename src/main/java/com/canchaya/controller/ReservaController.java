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

import com.canchaya.domain.Rol;
import com.canchaya.domain.Usuario;
import com.canchaya.repository.UsuarioRepository;
import com.canchaya.service.ReservaService;

@Controller
public class ReservaController {

    private final ReservaService service;
    private final UsuarioRepository usuarios;

    public ReservaController(ReservaService service, UsuarioRepository usuarios) {
        this.service = service;
        this.usuarios = usuarios;
    }

    private Usuario actor(Authentication auth) {
        return usuarios.findByCorreo(auth.getName()).orElseThrow();
    }

    @GetMapping("/reservas")
    public String listar(Authentication auth, Model model) {
        service.liberarVencidas();
        model.addAttribute("reservas", service.listar(actor(auth)));
        return "reservas";
    }

    @PostMapping("/reservas")
    public String crear(@RequestParam Long canchaId,
                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                        @RequestParam int hora,
                        @RequestParam(required = false) Long clienteId,
                        Authentication auth, RedirectAttributes ra) {
        service.liberarVencidas();
        Usuario u = actor(auth);
        try {
            if (u.getRol() != Rol.CLIENTE && u.getRol() != Rol.RECEPCIONISTA)
                throw new IllegalArgumentException("Tu rol no puede crear reservas.");
            Usuario cliente = u;
            if (u.getRol() == Rol.RECEPCIONISTA) {
                if (clienteId == null)
                    throw new IllegalArgumentException("Elige el cliente de la reserva.");
                cliente = usuarios.findById(clienteId).filter(x -> x.getRol() == Rol.CLIENTE)
                        .orElseThrow(() -> new IllegalArgumentException("El cliente no existe."));
            }
            service.crear(canchaId, fecha, hora, cliente);
            ra.addFlashAttribute("ok", "¡Reserva creada! El cliente debe pagar el abono en las próximas 2 horas para confirmarla.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return "redirect:/disponibilidad?canchaId=" + canchaId + "&fecha=" + fecha;
        }
        return "redirect:/reservas";
    }

    @PostMapping("/reservas/{id}/abono")
    public String abono(@PathVariable Long id, @RequestParam long valor,
                        Authentication auth, RedirectAttributes ra) {
        service.liberarVencidas();
        try {
            service.abonar(id, valor, actor(auth));
            ra.addFlashAttribute("ok", "Abono registrado. ¡Reserva confirmada!");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas";
    }

    @PostMapping("/reservas/{id}/saldo")
    public String saldo(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            service.pagarSaldo(id, actor(auth));
            ra.addFlashAttribute("ok", "Saldo registrado. La reserva quedó al día.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas";
    }

    @PostMapping("/reservas/{id}/cancelar")
    public String cancelar(@PathVariable Long id, Authentication auth, RedirectAttributes ra) {
        try {
            service.cancelar(id, actor(auth));
            ra.addFlashAttribute("ok", "Reserva cancelada. El horario quedó libre.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservas";
    }
}