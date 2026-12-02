package com.canchaya.security;

import java.time.LocalDateTime;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.canchaya.domain.Usuario;
import com.canchaya.repository.UsuarioRepository;

@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository repo;

    public UsuarioDetailsService(UsuarioRepository repo) {
        this.repo = repo;
    }

    @Override
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario u = repo.findByCorreo(correo)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales invalidas"));

        boolean bloqueada = u.getBloqueadoHasta() != null
                && u.getBloqueadoHasta().isAfter(LocalDateTime.now());

        return User.withUsername(u.getCorreo())
                .password(u.getClaveHash())
                .roles(u.getRol().name())
                .disabled(!u.isActivo())
                .accountLocked(bloqueada)
                .build();
    }
}