package com.canchaya.config;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.FlashMap;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.canchaya.service.BitacoraService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class AuditoriaInterceptor implements HandlerInterceptor {

    private final BitacoraService bitacora;

    public AuditoriaInterceptor(BitacoraService bitacora) {
        this.bitacora = bitacora;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                           Object handler, ModelAndView modelAndView) {
        if (!"POST".equals(request.getMethod())) return;
        String uri = request.getRequestURI();
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String usuario = (auth != null && auth.isAuthenticated() && !(auth instanceof AnonymousAuthenticationToken))
                ? auth.getName() : request.getParameter("correo");
        FlashMap flash = RequestContextUtils.getOutputFlashMap(request);
        String mensaje = null;
        if (flash != null && flash.get("error") != null) {
            mensaje = flash.get("error").toString();
        } else if (modelAndView != null && modelAndView.getModel().get("error") != null) {
            mensaje = modelAndView.getModel().get("error").toString();
        }
        boolean rechazado = mensaje != null;
        bitacora.registrar(usuario, accion(uri), rechazado ? mensaje : uri, rechazado ? "RECHAZADO" : "OK");
    }

    private String accion(String uri) {
        if (uri.equals("/reservas")) return "Reserva creada";
        if (uri.matches("/reservas/\\d+/abono")) return "Abono registrado";
        if (uri.matches("/reservas/\\d+/saldo")) return "Saldo recibido registrado";
        if (uri.matches("/reservas/\\d+/cancelar")) return "Reserva cancelada";
        if (uri.equals("/canchas")) return "Cancha creada";
        if (uri.equals("/canchas/tarifa")) return "Tarifa definida";
        if (uri.matches("/canchas/\\d+/estado")) return "Estado de cancha cambiado";
        if (uri.matches("/canchas/\\d+/eliminar")) return "Cancha eliminada";
        if (uri.equals("/mantenimiento")) return "Horarios bloqueados";
        if (uri.matches("/mantenimiento/\\d+/quitar")) return "Bloqueo quitado";
        if (uri.equals("/registro")) return "Cuenta de cliente creada";
        return "POST " + uri;
    }
}