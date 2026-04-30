package com.findyteam.domain.repository;

import com.findyteam.domain.Usuario;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;


@ApplicationScoped
public class UsuarioRepository implements PanacheRepository<Usuario> {

    public boolean existsByEmail(String email) {
        return count("email", email) > 0;
    }

    
    public Usuario findByEmail(String email) {
        return find("email", email).firstResult();
    }
}