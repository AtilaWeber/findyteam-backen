package com.findyteam.rest;

import com.findyteam.domain.Grupo;
import com.findyteam.domain.MembroGrupo;
import com.findyteam.domain.Usuario;
import com.findyteam.domain.enums.PapelMembroGrupo;
import com.findyteam.domain.enums.StatusMembroGrupo;
import com.findyteam.domain.repository.GrupoRepository;
import com.findyteam.domain.repository.MembroGrupoRepository;
import com.findyteam.domain.repository.UsuarioRepository;
import com.findyteam.rest.dto.AdicionarMembroGrupoRequest;
import com.findyteam.rest.dto.MembroGrupoDTO;

import io.quarkus.security.Authenticated;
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

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

@Path("/api/grupos/{id}/membros")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@SecurityRequirement(name = "jwt")
@Tag(name = "Membros de Grupo", description = "Operações de membros dentro de um grupo (listar e adicionar).")
public class MembroGrupoResource {

    @Inject
    GrupoRepository grupoRepository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    MembroGrupoRepository membroGrupoRepository;

    @GET
    @Operation(summary = "Listar membros do grupo", description = "Lista os membros vinculados ao grupo informado.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Lista de membros"),
            @APIResponse(responseCode = "404", description = "Grupo não encontrado"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public List<MembroGrupoDTO> listar(
            @Parameter(description = "ID do grupo.", required = true, example = "1")
            @PathParam("id") Long idGrupo
    ) {
        Grupo grupo = grupoRepository.findById(idGrupo);
        if (grupo == null) {
            throw new NotFoundException("Grupo não encontrado");
        }

        List<MembroGrupo> membros = membroGrupoRepository.list("grupo", grupo);
        return membros.stream().map(this::toDTO).toList();
    }

    @POST
    @Transactional
    @Operation(summary = "Adicionar membro ao grupo", description = "Adiciona um usuário como membro do grupo.")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Membro adicionado"),
            @APIResponse(responseCode = "400", description = "Dados inválidos"),
            @APIResponse(responseCode = "404", description = "Grupo/usuário não encontrado"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public Response adicionar(
            @Parameter(description = "ID do grupo.", required = true, example = "1")
            @PathParam("id") Long idGrupo,
            AdicionarMembroGrupoRequest request
    ) {
        Grupo grupo = grupoRepository.findById(idGrupo);
        if (grupo == null) {
            throw new NotFoundException("Grupo não encontrado");
        }

        if (request == null || request.idUsuario == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"mensagem\":\"idUsuario é obrigatório\"}")
                    .build();
        }

        Usuario usuario = usuarioRepository.findById(request.idUsuario);
        if (usuario == null) {
            throw new NotFoundException("Usuário não encontrado");
        }

        MembroGrupo mg = new MembroGrupo();
        mg.setGrupo(grupo);
        mg.setUsuario(usuario);

        PapelMembroGrupo papelDefault = PapelMembroGrupo.MEMBRO;
        PapelMembroGrupo papel = papelDefault;
        if (request.papel != null && !request.papel.isBlank()) {
            try {
                papel = PapelMembroGrupo.valueOf(request.papel.toUpperCase());
            } catch (IllegalArgumentException e) {
                papel = papelDefault;
            }
        }
        mg.setPapel(papel);

        mg.setStatus(StatusMembroGrupo.ATIVO);

        membroGrupoRepository.persist(mg);

        return Response.status(Response.Status.CREATED).entity(toDTO(mg)).build();
    }

    private MembroGrupoDTO toDTO(MembroGrupo mg) {
        MembroGrupoDTO dto = new MembroGrupoDTO();
        dto.id = mg.getId();
        dto.usuarioId = mg.getUsuario().getId();
        dto.nomeUsuario = mg.getUsuario().getNome();
        dto.papel = mg.getPapel() != null ? mg.getPapel().name() : null;
        dto.status = mg.getStatus() != null ? mg.getStatus().name() : null;
        dto.entrouEm = mg.getCriadoEm();
        return dto;
    }
}
