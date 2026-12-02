package com.canchaya.security;

import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AbstractAuthenticationFailureEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

import com.canchaya.service.BitacoraService;

@Component
public class LoginAuditoria {

    private final BitacoraService bitacora;

    public LoginAuditoria(BitacoraService bitacora) {
        this.bitacora = bitacora;
    }

    @EventListener
    public void exito(AuthenticationSuccessEvent e) {
        bitacora.registrar(e.getAuthentication().getName(), "Inicio de sesión", "Ingreso al sistema", "OK");
    }

    @EventListener
    public void fallo(AbstractAuthenticationFailureEvent e) {
        bitacora.registrar(e.getAuthentication().getName(), "Inicio de sesión", "Intento fallido", "RECHAZADO");
    }
}