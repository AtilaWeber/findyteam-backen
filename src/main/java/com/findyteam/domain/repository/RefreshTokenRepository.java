package com.findyteam.domain.repository;

import com.findyteam.domain.RefreshToken;
import com.findyteam.domain.Usuario;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class RefreshTokenRepository implements PanacheRepository<RefreshToken> {

    public RefreshToken findValidByHash(String tokenHash) {
        return find("tokenHash = ?1", tokenHash).firstResult();
    }

    public List<RefreshToken> listValidByUser(Usuario usuario) {
        return list("usuario = ?1 and revokedAt is null and expiresAt > ?2", usuario, LocalDateTime.now());
    }
}
