package com.findyteam.domain.service;

import com.findyteam.domain.RefreshToken;
import com.findyteam.domain.Usuario;
import com.findyteam.domain.repository.RefreshTokenRepository;
import com.findyteam.domain.repository.UsuarioRepository;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotAuthorizedException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Base64;

@ApplicationScoped
public class AuthService {

    // Access token curto (15 min) + Refresh token longo (30 dias)
    public static final Duration ACCESS_TOKEN_TTL = Duration.ofMinutes(15);
    public static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(30);

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    RefreshTokenRepository refreshTokenRepository;

    public String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new BadRequestException("senha é obrigatória");
        }
        // bcrypt com salt embutido
        return BcryptUtil.bcryptHash(plainPassword);
    }

    /**
     * Verifica senha com suporte a migração:
     * - Se o valor salvo parece bcrypt ($2a/$2b/$2y...), valida via bcrypt.
     * - Caso contrário, assume legado (senha em texto puro) e compara direto.
     *
     * Se for legado e a senha bater, o chamador pode optar por re-hash.
     */
    public PasswordCheckResult verifyPasswordWithLegacySupport(String plainPassword, String stored) {
        if (plainPassword == null || stored == null) return new PasswordCheckResult(false, false);

        boolean looksBcrypt = stored.startsWith("$2a$") || stored.startsWith("$2b$") || stored.startsWith("$2y$") || stored.startsWith("$2$");
        if (looksBcrypt) {
            return new PasswordCheckResult(BcryptUtil.matches(plainPassword, stored), false);
        }

        // legado (texto puro)
        return new PasswordCheckResult(stored.equals(plainPassword), true);
    }

    public String gerarAccessToken(Usuario usuario) {
        return Jwt.issuer("findyteam-backend")
                .subject(usuario.getId().toString())
                .claim("id", usuario.getId())
                .claim("email", usuario.getEmail())
                .claim("nome", usuario.getNome())
                .expiresIn(ACCESS_TOKEN_TTL)
                .sign();
    }

    /**
     * Gera um refresh token bruto (para o cliente) e retorna:
     * - raw token (para retornar ao cliente)
     * - hash do token (para persistir)
     */
    public TokenPair gerarRefreshToken() {
        byte[] bytes = new byte[64];
        SECURE_RANDOM.nextBytes(bytes);

        // Base64 URL-safe, sem padding
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        String hash = sha256Base64Url(raw);

        return new TokenPair(raw, hash);
    }

    public String sha256Base64Url(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hashed);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 não disponível", e);
        }
    }

    @Transactional
    public AuthResult login(String email, String senha, String ip) {
        if (email == null || email.isBlank() || senha == null || senha.isBlank()) {
            throw new BadRequestException("email e senha são obrigatórios");
        }

        Usuario usuario = usuarioRepository.findByEmail(email);
        if (usuario == null) {
            throw new NotAuthorizedException("Usuário ou senha inválidos");
        }

        PasswordCheckResult check = verifyPasswordWithLegacySupport(senha, usuario.getSenhaHash());
        if (!check.ok) {
            throw new NotAuthorizedException("Usuário ou senha inválidos");
        }

        // Migração automática: se estava em texto puro, re-hash e salva.
        if (check.wasLegacyPlaintext) {
            usuario.setSenhaHash(hashPassword(senha));
        }

        String accessToken = gerarAccessToken(usuario);

        TokenPair refreshPair = gerarRefreshToken();
        RefreshToken rt = new RefreshToken();
        rt.setUsuario(usuario);
        rt.setTokenHash(refreshPair.tokenHash);
        rt.setExpiresAt(LocalDateTime.now().plus(REFRESH_TOKEN_TTL));
        rt.setCreatedByIp(ip);

        refreshTokenRepository.persist(rt);

        return new AuthResult(accessToken, refreshPair.rawToken, usuario);
    }

    @Transactional
    public AuthResult refresh(String refreshTokenRaw, String ip) {
        if (refreshTokenRaw == null || refreshTokenRaw.isBlank()) {
            throw new BadRequestException("refreshToken é obrigatório");
        }

        String tokenHash = sha256Base64Url(refreshTokenRaw);
        RefreshToken current = refreshTokenRepository.find("tokenHash", tokenHash).firstResult();

        if (current == null || current.isRevoked() || current.isExpired()) {
            throw new NotAuthorizedException("Refresh token inválido/expirado");
        }

        // Rotação: revoga o atual e gera um novo
        Usuario usuario = current.getUsuario();

        TokenPair nextPair = gerarRefreshToken();

        RefreshToken next = new RefreshToken();
        next.setUsuario(usuario);
        next.setTokenHash(nextPair.tokenHash);
        next.setExpiresAt(LocalDateTime.now().plus(REFRESH_TOKEN_TTL));
        next.setCreatedByIp(ip);

        refreshTokenRepository.persist(next);

        current.setRevokedAt(LocalDateTime.now());
        current.setRevokedByIp(ip);
        current.setReplacedByTokenHash(nextPair.tokenHash);

        String accessToken = gerarAccessToken(usuario);
        return new AuthResult(accessToken, nextPair.rawToken, usuario);
    }

    @Transactional
    public void logout(String refreshTokenRaw, String ip) {
        if (refreshTokenRaw == null || refreshTokenRaw.isBlank()) {
            throw new BadRequestException("refreshToken é obrigatório");
        }

        String tokenHash = sha256Base64Url(refreshTokenRaw);
        RefreshToken current = refreshTokenRepository.find("tokenHash", tokenHash).firstResult();
        if (current == null) {
            // Idempotente: nada a fazer
            return;
        }
        if (!current.isRevoked()) {
            current.setRevokedAt(LocalDateTime.now());
            current.setRevokedByIp(ip);
        }
    }

    public static class TokenPair {
        public final String rawToken;
        public final String tokenHash;

        public TokenPair(String rawToken, String tokenHash) {
            this.rawToken = rawToken;
            this.tokenHash = tokenHash;
        }
    }

    public static class AuthResult {
        public final String accessToken;
        public final String refreshToken;
        public final Usuario usuario;

        public AuthResult(String accessToken, String refreshToken, Usuario usuario) {
            this.accessToken = accessToken;
            this.refreshToken = refreshToken;
            this.usuario = usuario;
        }
    }

    public static class PasswordCheckResult {
        public final boolean ok;
        public final boolean wasLegacyPlaintext;

        public PasswordCheckResult(boolean ok, boolean wasLegacyPlaintext) {
            this.ok = ok;
            this.wasLegacyPlaintext = wasLegacyPlaintext;
        }
    }
}
