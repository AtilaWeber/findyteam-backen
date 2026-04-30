package com.findyteam.rest;

import com.findyteam.domain.Categoria;
import com.findyteam.domain.repository.CategoriaRepository;
import com.findyteam.rest.dto.CategoriaDTO;
import com.findyteam.rest.dto.CriarCategoriaRequest;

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
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.List;

@Path("/api/categorias")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Authenticated
@SecurityRequirement(name = "jwt")
@Tag(name = "Categorias", description = "Cadastro e listagem de categorias/jogos.")
public class CategoriaResource {

    @Inject
    CategoriaRepository categoriaRepository;

    @GET
    @Operation(summary = "Listar categorias", description = "Lista categorias/jogos. Pode filtrar pelo parâmetro 'ativo'.")
    @APIResponse(responseCode = "200", description = "Lista")
    public List<CategoriaDTO> listar(
            @Parameter(description = "Filtra por ativo/inativo. Se omitido, retorna todos.")
            @QueryParam("ativo") Boolean ativo
    ) {
        List<Categoria> list = categoriaRepository.listar(ativo);
        return list.stream().map(this::toDTO).toList();
    }

    @GET
    @Path("/{id}")
    @Operation(summary = "Buscar categoria por ID", description = "Retorna uma categoria/jogo pelo ID.")
    @APIResponses({
            @APIResponse(responseCode = "200", description = "Categoria encontrada"),
            @APIResponse(responseCode = "404", description = "Categoria não encontrada")
    })
    public CategoriaDTO buscarPorId(
            @Parameter(description = "ID da categoria.", required = true, example = "1")
            @PathParam("id") Long id
    ) {
        Categoria categoria = categoriaRepository.findById(id);
        if (categoria == null) {
            throw new NotFoundException("Categoria não encontrada: " + id);
        }
        return toDTO(categoria);
    }

    @POST
    @Transactional
    @Operation(summary = "Criar categoria", description = "Cria uma categoria/jogo.")
    @APIResponses({
            @APIResponse(responseCode = "201", description = "Criado"),
            @APIResponse(responseCode = "400", description = "Dados inválidos"),
            @APIResponse(responseCode = "401", description = "Não autenticado")
    })
    public Response criar(CriarCategoriaRequest request) {
        if (request == null || request.nome == null || request.nome.isBlank()) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"mensagem\":\"nome é obrigatório\"}")
                    .build();
        }

        Categoria existente = categoriaRepository.findByNomeIgnoreCase(request.nome);
        if (existente != null) {
            return Response.ok(toDTO(existente)).build();
        }

        Categoria c = new Categoria();
        c.setNome(request.nome.trim());
        c.setAtivo(true);
        categoriaRepository.persist(c);

        return Response.status(Response.Status.CREATED).entity(toDTO(c)).build();
    }

    private CategoriaDTO toDTO(Categoria c) {
        CategoriaDTO dto = new CategoriaDTO();
        dto.id = c.getId();
        dto.nome = c.getNome();
        dto.ativo = c.isAtivo();
        return dto;
    }
}
