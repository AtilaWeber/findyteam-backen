package com.findyteam.rest;

import java.util.List;

import com.findyteam.domain.Evento;
import com.findyteam.domain.enums.TipoEvento;
import com.findyteam.domain.service.EventoService;
import com.findyteam.rest.dto.CriarEventoRequest;
import com.findyteam.rest.dto.EventoResponse;
import com.findyteam.rest.dto.ParticipacaoResponse;
import com.findyteam.rest.dto.ProximoItemDTO;

import io.quarkus.security.Authenticated;
import jakarta.inject.Inject;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/eventos")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Authenticated
@SecurityRequirement(name = "jwt")
@Tag(name = "Eventos e Jogos", description = "Criação e consulta de eventos/jogos e participação do usuário.")
public class EventoResource {

    @Inject
    EventoService eventoService;

    /** Cria um EVENTO */
    @POST
    @Operation(summary = "Criar evento", description = "Cria um evento do tipo EVENTO.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Evento criado"),
            @APIResponse(responseCode = "400", description = "Dados inválidos"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public EventoResponse criarEvento(CriarEventoRequest req) {
        Evento e = eventoService.criar(req, TipoEvento.EVENTO);
        return toResponse(e);
    }

    /** Cria um JOGO */
    @POST
    @Path("/jogos")
    @Operation(summary = "Criar jogo", description = "Cria um evento do tipo JOGO.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Jogo criado"),
            @APIResponse(responseCode = "400", description = "Dados inválidos"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public EventoResponse criarJogo(CriarEventoRequest req) {
        Evento e = eventoService.criar(req, TipoEvento.JOGO);
        return toResponse(e);
    }

    @GET
    @Path("/proximos/eventos")
    @Operation(summary = "Próximos eventos", description = "Retorna próximos eventos, opcionalmente filtrando por grupo (idGrupo/grupoId).")
    @APIResponse(responseCode = "200", description = "Lista de próximos eventos")
    public List<ProximoItemDTO> proximosEventos(
            @Parameter(description = "ID do grupo (compatibilidade).", example = "1")
            @QueryParam("idGrupo") Long idGrupo,
            @Parameter(description = "ID do grupo.", example = "1")
            @QueryParam("grupoId") Long grupoId,
            @Parameter(description = "Quantidade máxima de itens retornados.", example = "3")
            @DefaultValue("3") @QueryParam("limite") int limite
    ) {
        Long gid = (idGrupo != null ? idGrupo : grupoId);
        return eventoService.listarProximos(TipoEvento.EVENTO, gid, limite)
                .stream().map(this::toProximo).toList();
    }

    @GET
    @Path("/proximos/jogos")
    @Operation(summary = "Próximos jogos", description = "Retorna próximos jogos, opcionalmente filtrando por grupo (idGrupo/grupoId).")
    @APIResponse(responseCode = "200", description = "Lista de próximos jogos")
    public List<ProximoItemDTO> proximosJogos(
            @Parameter(description = "ID do grupo (compatibilidade).", example = "1")
            @QueryParam("idGrupo") Long idGrupo,
            @Parameter(description = "ID do grupo.", example = "1")
            @QueryParam("grupoId") Long grupoId,
            @Parameter(description = "Quantidade máxima de itens retornados.", example = "3")
            @DefaultValue("3") @QueryParam("limite") int limite
    ) {
        Long gid = (idGrupo != null ? idGrupo : grupoId);
        return eventoService.listarProximos(TipoEvento.JOGO, gid, limite)
                .stream().map(this::toProximo).toList();
    }

    // ================== PARTICIPAÇÃO DO USUÁRIO ==================

    /** Usuário logado participa do evento/jogo (idEvento no path). */
    @POST
    @Path("/{id}/participar")
    @Operation(summary = "Participar de evento/jogo", description = "Registra a participação do usuário logado no evento/jogo informado.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Participação registrada"),
            @APIResponse(responseCode = "404", description = "Evento não encontrado"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public Response participar(@PathParam("id") Long idEvento) {
        var pe = eventoService.participar(idEvento);
        ParticipacaoResponse resp = new ParticipacaoResponse();
        resp.mensagem = "Participação registrada";
        resp.idParticipacao = pe.getId();
        return Response.ok(resp).build();
    }

    /** Usuário logado sai do evento/jogo (remove vínculo). Idempotente. */
    @DELETE
    @Path("/{id}/sair")
    @Operation(summary = "Sair de evento/jogo", description = "Remove a participação do usuário logado no evento/jogo (idempotente).")
    @APIResponses({
            @APIResponse(responseCode = "204", description = "Participação removida (ou já não existia)"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public Response sair(@PathParam("id") Long idEvento) {
        eventoService.sair(idEvento);
        return Response.noContent().build();
    }

    /** Lista eventos que o usuário está participando. */
    @GET
    @Path("/me/participando/eventos")
    @Operation(summary = "Meus eventos (participando)", description = "Lista eventos em que o usuário logado está participando.")
    @APIResponse(responseCode = "200", description = "Lista de eventos")
    public List<ProximoItemDTO> meusEventosParticipando(
            @Parameter(description = "Se true, retorna somente itens futuros (por data/hora).", example = "true")
            @DefaultValue("true") @QueryParam("futuros") boolean futuros,
            @Parameter(description = "Quantidade máxima de itens retornados.", example = "50")
            @DefaultValue("50") @QueryParam("limite") int limite
    ) {
        return eventoService.listarParticipando(TipoEvento.EVENTO, futuros, limite)
                .stream().map(this::toProximo).toList();
    }

    /** Lista jogos que o usuário está participando. */
    @GET
    @Path("/me/participando/jogos")
    @Operation(summary = "Meus jogos (participando)", description = "Lista jogos em que o usuário logado está participando.")
    @APIResponse(responseCode = "200", description = "Lista de jogos")
    public List<ProximoItemDTO> meusJogosParticipando(
            @Parameter(description = "Se true, retorna somente itens futuros (por data/hora).", example = "true")
            @DefaultValue("true") @QueryParam("futuros") boolean futuros,
            @Parameter(description = "Quantidade máxima de itens retornados.", example = "50")
            @DefaultValue("50") @QueryParam("limite") int limite
    ) {
        return eventoService.listarParticipando(TipoEvento.JOGO, futuros, limite)
                .stream().map(this::toProximo).toList();
    }

    /**
     * Lista eventos que o usuário NÃO participa, mas pertencem a grupos em que ele é membro.
     */
    @GET
    @Path("/me/disponiveis/eventos")
    @Operation(summary = "Eventos disponíveis", description = "Lista eventos de grupos em que o usuário é membro, mas que ele ainda NÃO está participando.")
    @APIResponse(responseCode = "200", description = "Lista de eventos disponíveis")
    public List<ProximoItemDTO> meusEventosDisponiveis(
            @Parameter(description = "Se true, retorna somente itens futuros (por data/hora).", example = "true")
            @DefaultValue("true") @QueryParam("futuros") boolean futuros,
            @Parameter(description = "Quantidade máxima de itens retornados.", example = "50")
            @DefaultValue("50") @QueryParam("limite") int limite
    ) {
        return eventoService.listarDisponiveis(TipoEvento.EVENTO, futuros, limite)
                .stream().map(this::toProximo).toList();
    }

    /**
     * Lista jogos que o usuário NÃO participa, mas pertencem a grupos em que ele é membro.
     */
    @GET
    @Path("/me/disponiveis/jogos")
    @Operation(summary = "Jogos disponíveis", description = "Lista jogos de grupos em que o usuário é membro, mas que ele ainda NÃO está participando.")
    @APIResponse(responseCode = "200", description = "Lista de jogos disponíveis")
    public List<ProximoItemDTO> meusJogosDisponiveis(
            @Parameter(description = "Se true, retorna somente itens futuros (por data/hora).", example = "true")
            @DefaultValue("true") @QueryParam("futuros") boolean futuros,
            @Parameter(description = "Quantidade máxima de itens retornados.", example = "50")
            @DefaultValue("50") @QueryParam("limite") int limite
    ) {
        return eventoService.listarDisponiveis(TipoEvento.JOGO, futuros, limite)
                .stream().map(this::toProximo).toList();
    }

    // ================== MAPPERS ==================

    private EventoResponse toResponse(Evento e) {
        EventoResponse dto = new EventoResponse();
        dto.id = e.getId();
        dto.idGrupo = (e.getGrupo() != null ? e.getGrupo().getId() : null);
        dto.idCategoria = (e.getCategoria() != null ? e.getCategoria().getId() : null);
        dto.titulo = e.getTitulo();
        dto.descricao = e.getDescricao();
        dto.localTexto = e.getLocalTexto();
        dto.dataHoraInicio = e.getDataHoraInicio();
        dto.dataHoraFim = e.getDataHoraFim();
        dto.maxJogadores = e.getMaxJogadores();
        dto.publico = e.isPublico();
        dto.status = (e.getStatus() != null ? e.getStatus().name() : null);
        dto.tipo = (e.getTipo() != null ? e.getTipo().name() : null);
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
