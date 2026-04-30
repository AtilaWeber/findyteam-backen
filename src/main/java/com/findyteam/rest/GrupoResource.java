package com.findyteam.rest;

import java.time.LocalDateTime;
import java.util.List;

import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import com.findyteam.domain.Evento;
import com.findyteam.domain.Grupo;
import com.findyteam.domain.MembroGrupo;
import com.findyteam.domain.Usuario;
import com.findyteam.domain.enums.PapelMembroGrupo;
import com.findyteam.domain.enums.StatusMembroGrupo;
import com.findyteam.domain.enums.TipoEvento;
import com.findyteam.domain.repository.GrupoRepository;
import com.findyteam.domain.repository.MembroGrupoRepository;
import com.findyteam.domain.repository.UsuarioRepository;
import com.findyteam.domain.service.EventoService;
import com.findyteam.domain.service.GrupoService;
import com.findyteam.rest.dto.CategoriaDTO;
import com.findyteam.rest.dto.CriarGrupoRequest;
import com.findyteam.rest.dto.GrupoResumoResponse;
import com.findyteam.rest.dto.MembroGrupoDTO;
import com.findyteam.rest.dto.PagedResponse;
import com.findyteam.rest.dto.ProximoItemDTO;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/api/grupos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@SecurityRequirement(name = "jwt")
@Tag(name = "Grupos", description = "Operações de grupos: listar, criar, entrar/sair e consultar próximos eventos/jogos do grupo.")
public class GrupoResource {

    @Inject
    GrupoService grupoService;

    @Inject
    EventoService eventoService;

    @Inject
    GrupoRepository grupoRepository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    MembroGrupoRepository membroGrupoRepository;

    @Inject
    JsonWebToken jwt;

    @GET
    @Operation(summary = "Listar grupos", description = "Retorna todos os grupos (resumo).")
    @APIResponse(responseCode = "200", description = "Lista de grupos")
    public List<GrupoResumoResponse> listar() {
        return grupoService.listar();
    }

    /** Lista grupos que o usuário logado participa (membro ativo). */
    @GET
    @Path("/me")
    @Operation(summary = "Listar meus grupos", description = "Retorna os grupos em que o usuário logado é membro (ativo).")
    @APIResponse(responseCode = "200", description = "Lista de grupos do usuário")
    public List<GrupoResumoResponse> listarMeusGrupos() {
        Long userId = getUserIdFromToken();
        return grupoService.listarGruposDoUsuario(userId);
    }

    @GET
    @Path("/paginado")
    @Operation(summary = "Listar grupos (paginado)", description = "Lista grupos com paginação.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Página de grupos")
    })
    public PagedResponse<GrupoResumoResponse> listarPaginado(
            @Parameter(description = "Número da página (0-based).", example = "0")
            @QueryParam("page") @DefaultValue("0") int page,
            @Parameter(description = "Tamanho da página.", example = "10")
            @QueryParam("size") @DefaultValue("10") int size
    ) {
        return grupoService.listarPaginado(page, size);
    }

    // ================== EVENTOS/JOGOS DO GRUPO ==================

    @GET
    @Path("/{id}/proximos/eventos")
    @Operation(summary = "Próximos eventos do grupo", description = "Retorna os próximos eventos do grupo informado.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Lista de próximos eventos do grupo"),
            @APIResponse(responseCode = "404", description = "Grupo não encontrado")
    })
    public List<ProximoItemDTO> proximosEventosDoGrupo(
            @Parameter(description = "ID do grupo.", required = true, example = "1")
            @PathParam("id") Long idGrupo,
            @Parameter(description = "Quantidade máxima de itens retornados.", example = "3")
            @DefaultValue("3") @QueryParam("limite") int limite
    ) {
        return eventoService.listarProximos(TipoEvento.EVENTO, idGrupo, limite)
                .stream().map(this::toProximo).toList();
    }

    @GET
    @Path("/{id}/proximos/jogos")
    @Operation(summary = "Próximos jogos do grupo", description = "Retorna os próximos jogos do grupo informado.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Lista de próximos jogos do grupo"),
            @APIResponse(responseCode = "404", description = "Grupo não encontrado")
    })
    public List<ProximoItemDTO> proximosJogosDoGrupo(
            @Parameter(description = "ID do grupo.", required = true, example = "1")
            @PathParam("id") Long idGrupo,
            @Parameter(description = "Quantidade máxima de itens retornados.", example = "3")
            @DefaultValue("3") @QueryParam("limite") int limite
    ) {
        return eventoService.listarProximos(TipoEvento.JOGO, idGrupo, limite)
                .stream().map(this::toProximo).toList();
    }

    @POST
    @Operation(summary = "Criar grupo", description = "Cria um novo grupo.")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Grupo criado"),
            @APIResponse(responseCode = "400", description = "Dados inválidos"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public Response criar(@Valid CriarGrupoRequest request) {
        Object emailClaim = (jwt != null) ? jwt.getClaim("email") : null;
        String email = (emailClaim != null) ? emailClaim.toString() : null;

        var criado = grupoService.criarGrupo(request, email);
        return Response.status(Response.Status.CREATED).entity(criado).build();
    }

    // ================== CATEGORIAS DO GRUPO ==================

    @GET
    @Path("/{id}/categorias")
    @Operation(summary = "Listar categorias do grupo", description = "Retorna as categorias/jogos associados ao grupo.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Lista de categorias"),
            @APIResponse(responseCode = "404", description = "Grupo não encontrado")
    })
    public List<CategoriaDTO> listarCategoriasDoGrupo(
            @Parameter(description = "ID do grupo.", required = true, example = "1")
            @PathParam("id") Long idGrupo
    ) {
        return grupoService.listarCategoriasDoGrupo(idGrupo);
    }

    @PUT
    @Path("/{id}/categorias/{idCategoria}")
    @Operation(summary = "Adicionar categoria ao grupo", description = "Adiciona uma categoria ao grupo (idempotente).")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "IDs de categorias atualizados"),
            @APIResponse(responseCode = "400", description = "Categoria inválida"),
            @APIResponse(responseCode = "404", description = "Grupo não encontrado")
    })
    public List<Long> adicionarCategoria(
            @PathParam("id") Long idGrupo,
            @PathParam("idCategoria") Long idCategoria
    ) {
        return grupoService.adicionarCategoriaNoGrupo(idGrupo, idCategoria);
    }

    /**
     * Remoção via PUT (conforme solicitado). Mantive idempotente e retornando a lista atual.
     * Se preferir padrão REST, podemos expor também um DELETE no mesmo path.
     */
    @PUT
    @Path("/{id}/categorias/{idCategoria}/remover")
    @Operation(summary = "Remover categoria do grupo", description = "Remove uma categoria do grupo (idempotente).")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "IDs de categorias atualizados"),
            @APIResponse(responseCode = "400", description = "Categoria inválida"),
            @APIResponse(responseCode = "404", description = "Grupo não encontrado")
    })
    public List<Long> removerCategoria(
            @PathParam("id") Long idGrupo,
            @PathParam("idCategoria") Long idCategoria
    ) {
        return grupoService.removerCategoriaDoGrupo(idGrupo, idCategoria);
    }

    /** Usuário logado entra no grupo. */
    @POST
    @Path("/{id}/participar")
    @Transactional
    @Operation(summary = "Participar do grupo", description = "Usuário logado entra no grupo informado (idempotente).")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Participação criada"),
            @APIResponse(responseCode = "200", description = "Usuário já era membro (retorna o vínculo existente)"),
            @APIResponse(responseCode = "404", description = "Grupo/usuário não encontrado"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public Response participar(@PathParam("id") Long idGrupo) {
        Grupo grupo = grupoRepository.findById(idGrupo);
        if (grupo == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"mensagem\":\"Grupo não encontrado\"}")
                    .build();
        }

        Long userId = getUserIdFromToken();
        Usuario usuario = usuarioRepository.findById(userId);
        if (usuario == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"mensagem\":\"Usuário não encontrado\"}")
                    .build();
        }

        MembroGrupo existente = membroGrupoRepository.find(
                "grupo.id = ?1 and usuario.id = ?2", idGrupo, userId
        ).firstResult();

        if (existente != null) {
            return Response.ok(toDTO(existente)).build();
        }

        MembroGrupo mg = new MembroGrupo();
        mg.setGrupo(grupo);
        mg.setUsuario(usuario);
        mg.setPapel(PapelMembroGrupo.MEMBRO);
        mg.setStatus(StatusMembroGrupo.ATIVO);
        mg.setEntrouEm(LocalDateTime.now());
        membroGrupoRepository.persist(mg);

        return Response.status(Response.Status.CREATED).entity(toDTO(mg)).build();
    }

    /** Usuário logado sai do grupo (remove vínculo). Idempotente. */
    @DELETE
    @Path("/{id}/sair")
    @Transactional
    @Operation(summary = "Sair do grupo", description = "Usuário logado sai do grupo informado (idempotente).")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Vínculo removido (ou já não existia)"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public Response sair(@PathParam("id") Long idGrupo) {
        Long userId = getUserIdFromToken();
        MembroGrupo existente = membroGrupoRepository.find(
                "grupo.id = ?1 and usuario.id = ?2", idGrupo, userId
        ).firstResult();

        if (existente != null) {
            membroGrupoRepository.delete(existente);
        }
        return Response.noContent().build();
    }

    // ================= helpers =================

    private Long getUserIdFromToken() {
        if (jwt == null) throw new jakarta.ws.rs.NotAuthorizedException("JWT não disponível");

        Object idClaim = jwt.getClaim("id");
        if (idClaim != null) {
            return Long.valueOf(String.valueOf(idClaim));
        }

        String sub = jwt.getSubject();
        if (sub != null && !sub.isBlank()) {
            return Long.valueOf(sub);
        }

        throw new jakarta.ws.rs.NotAuthorizedException("Token sem 'id' e sem 'sub'");
    }

    private MembroGrupoDTO toDTO(MembroGrupo mg) {
        MembroGrupoDTO dto = new MembroGrupoDTO();
        dto.id = mg.getId();
        dto.usuarioId = mg.getUsuario() != null ? mg.getUsuario().getId() : null;
        dto.nomeUsuario = mg.getUsuario() != null ? mg.getUsuario().getNome() : null;
        dto.papel = mg.getPapel() != null ? mg.getPapel().name() : null;
        dto.status = mg.getStatus() != null ? mg.getStatus().name() : null;
        dto.entrouEm = mg.getEntrouEm() != null ? mg.getEntrouEm() : mg.getCriadoEm();
        return dto;
    }

    private ProximoItemDTO toProximo(Evento e) {
        ProximoItemDTO dto = new ProximoItemDTO();
        dto.id = e.getId();
        dto.titulo = e.getTitulo();
        dto.dataHoraInicio = e.getDataHoraInicio();
        dto.tipo = (e.getTipo() != null ? e.getTipo().name() : null);
        dto.grupoId = (e.getGrupo() != null ? e.getGrupo().getId() : null);
        return dto;
    }
}
