package com.canchaya.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.canchaya.domain.Rol;
import com.canchaya.domain.Usuario;
import com.canchaya.repository.UsuarioRepository;

@Configuration
@Profile("dev")
public class DatosDePrueba {

    @Bean
    CommandLineRunner cargarUsuarios(UsuarioRepository repo, PasswordEncoder encoder) {
        return args -> {
            if (repo.count() > 0) return;
            String clave = encoder.encode("Prueba123");
            repo.save(new Usuario("Carlos Mendoza", "admin@canchaya.test", clave, Rol.ADMINISTRADOR));
            repo.save(new Usuario("Laura Rojas", "recepcion@canchaya.test", clave, Rol.RECEPCIONISTA));
            repo.save(new Usuario("Juan Pérez", "cliente@canchaya.test", clave, Rol.CLIENTE));
            repo.save(new Usuario("Andrés Quintero", "mantenimiento@canchaya.test", clave, Rol.MANTENIMIENTO));
            repo.save(new Usuario("Valentina Ortiz", "auditor@canchaya.test", clave, Rol.AUDITOR));
        };
    }
}