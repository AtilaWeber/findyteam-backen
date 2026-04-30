package com.findyteam.rest;

import com.findyteam.domain.Usuario;
import com.findyteam.domain.repository.UsuarioRepository;
import com.findyteam.domain.service.AuthService;
import com.findyteam.rest.dto.AuthResponse;
import com.findyteam.rest.dto.CriarUsuarioRequest;
import com.findyteam.rest.dto.LoginRequest;
import com.findyteam.rest.dto.RefreshTokenRequest;
import com.findyteam.rest.dto.UsuarioDTO;

import io.quarkus.security.Authenticated;
import io.vertx.core.http.HttpServerRequest;
import jakarta.annotation.security.PermitAll;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/usuarios")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Usuários e Autenticação", description = "Cadastro, login, refresh e endpoints de usuário.")
public class UsuarioResource {

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    AuthService authService;

    @Inject
    HttpServerRequest httpRequest;

    /**
     * Cadastro (público).
     */
    @POST
    @PermitAll
    @Transactional
    @Operation(summary = "Cadastrar usuário", description = "Cadastro público de usuário.")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Usuário cadastrado"),
            @APIResponse(responseCode = "400", description = "Dados inválidos"),
            @APIResponse(responseCode = "409", description = "E-mail já cadastrado")
    })
    public Response criarUsuario(CriarUsuarioRequest request) {
        if (request == null || request.email == null || request.email.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"mensagem\":\"email é obrigatório\"}")
                    .build();
        }
        if (request.senha == null || request.senha.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"mensagem\":\"senha é obrigatória\"}")
                    .build();
        }
        if (usuarioRepository.existsByEmail(request.email)) {
            return Response.status(Response.Status.CONFLICT)
                    .entity("{\"mensagem\":\"E-mail já cadastrado\"}")
                    .build();
        }

        Usuario usuario = new Usuario();
        usuario.setNome(request.nome);
        usuario.setEmail(request.email);

        // ✅ Hash seguro (bcrypt)
        usuario.setSenhaHash(authService.hashPassword(request.senha));

        usuarioRepository.persist(usuario);

        UsuarioDTO dto = toDTO(usuario);
        return Response.status(Response.Status.CREATED).entity(dto).build();
    }

    /**
     * Login (público).
     * Retorna:
     * - token: access token (curto)
     * - refreshToken: token longo (para renovar sem login)
     */
    @POST
    @Path("/login")
    @PermitAll
    @Transactional
    @Operation(summary = "Login", description = "Autentica e retorna access token + refresh token.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Login efetuado"),
            @APIResponse(responseCode = "400", description = "Dados inválidos"),
            @APIResponse(responseCode = "401", description = "Credenciais inválidas")
    })
    public Response login(LoginRequest request) {
        String ip = getClientIp();
        AuthService.AuthResult result = authService.login(
                request != null ? request.email : null,
                request != null ? request.senha : null,
                ip
        );

        AuthResponse auth = new AuthResponse();
        auth.token = result.accessToken;
        auth.refreshToken = result.refreshToken;
        auth.usuario = toDTO(result.usuario);

        return Response.ok(auth).build();
    }

    /**
     * Refresh (público): troca refreshToken por um novo accessToken + novo refreshToken (rotação).
     */
    @POST
    @Path("/refresh")
    @PermitAll
    @Transactional
    @Operation(summary = "Refresh", description = "Troca refreshToken por novo access token e novo refresh token (rotação).")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Tokens renovados"),
            @APIResponse(responseCode = "400", description = "Request inválida"),
            @APIResponse(responseCode = "401", description = "Refresh token inválido/revogado")
    })
    public Response refresh(RefreshTokenRequest request) {
        String ip = getClientIp();
        AuthService.AuthResult result = authService.refresh(
                request != null ? request.refreshToken : null,
                ip
        );

        AuthResponse auth = new AuthResponse();
        auth.token = result.accessToken;
        auth.refreshToken = result.refreshToken;
        auth.usuario = toDTO(result.usuario);

        return Response.ok(auth).build();
    }

    /**
     * Logout (público): revoga o refreshToken informado.
     * Idempotente: se já estiver revogado/inexistente, retorna 204 mesmo assim.
     */
    @POST
    @Path("/logout")
    @PermitAll
    @Transactional
    @Operation(summary = "Logout", description = "Revoga o refreshToken informado (idempotente).")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Logout efetuado (ou token já revogado)")
    })
    public Response logout(RefreshTokenRequest request) {
        String ip = getClientIp();
        authService.logout(request != null ? request.refreshToken : null, ip);
        return Response.noContent().build();
    }

    /**
     * Endpoint protegido: requer Bearer JWT.
     */
    @GET
    @Path("{id}")
    @Authenticated
    @SecurityRequirement(name = "jwt")
    @Operation(summary = "Obter usuário", description = "Retorna dados do usuário por ID (requer JWT).")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Usuário retornado"),
            @APIResponse(responseCode = "404", description = "Usuário não encontrado"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public Response obterUsuario(@PathParam("id") Long id) {
        Usuario usuario = usuarioRepository.findById(id);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }
        return Response.ok(toDTO(usuario)).build();
    }

    private UsuarioDTO toDTO(Usuario u) {
        UsuarioDTO dto = new UsuarioDTO();
        dto.id = u.getId();
        dto.nome = u.getNome();
        dto.email = u.getEmail();
        dto.urlAvatar = u.getUrlAvatar();
        dto.fraseMotivacional = u.getFraseMotivacional();
        dto.criadoEm = u.getCriadoEm();
        return dto;
    }

    private String getClientIp() {
        try {
            if (httpRequest != null && httpRequest.remoteAddress() != null) {
                return httpRequest.remoteAddress().host();
            }
        } catch (Exception ignored) {}
        return null;
    }
}
