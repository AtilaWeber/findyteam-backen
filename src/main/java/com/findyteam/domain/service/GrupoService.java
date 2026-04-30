package com.findyteam.domain.service;

import com.findyteam.domain.Categoria;
import com.findyteam.domain.Grupo;
import com.findyteam.domain.MembroGrupo;
import com.findyteam.domain.repository.CategoriaRepository;
import com.findyteam.domain.repository.GrupoRepository;
import com.findyteam.domain.repository.MembroGrupoRepository;
import com.findyteam.domain.repository.UsuarioRepository;
import com.findyteam.rest.dto.CategoriaDTO;
import com.findyteam.rest.dto.CriarGrupoRequest;
import com.findyteam.rest.dto.GrupoResponse;
import com.findyteam.rest.dto.GrupoResumoResponse;
import com.findyteam.rest.dto.PagedResponse;

import io.quarkus.hibernate.orm.panache.Panache;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class GrupoService {

    @Inject
    GrupoRepository grupoRepository;

    @Inject
    MembroGrupoRepository membroGrupoRepository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    CategoriaRepository categoriaRepository;

    @Transactional
    public GrupoResponse criarGrupo(CriarGrupoRequest req, String emailUsuarioLogado) {
        if (req == null) throw new BadRequestException("Body obrigatório.");
        if (req.nome == null || req.nome.isBlank()) throw new BadRequestException("nome é obrigatório.");
        if (emailUsuarioLogado == null || emailUsuarioLogado.isBlank()) {
            throw new BadRequestException("Token sem email (claim 'email').");
        }

        var dono = usuarioRepository.findByEmail(emailUsuarioLogado);
        if (dono == null) {
            throw new NotFoundException("Usuário logado não encontrado: " + emailUsuarioLogado);
        }

        Grupo g = new Grupo();
        g.setNome(req.nome.trim());
        g.setDescricao(req.descricao);
        g.setPublico(req.publico != null ? req.publico : true);
        g.setUrlAvatar(req.urlAvatar);
        g.setDono(dono);

        // Persistimos primeiro para garantir ID
        grupoRepository.persist(g);
        Panache.getEntityManager().flush();

        if (req.idsCategorias != null) {
            for (Long idCategoria : req.idsCategorias) {
                if (idCategoria == null) continue;
                Categoria categoria = categoriaRepository.findById(idCategoria);
                if (categoria == null) {
                    throw new NotFoundException("Categoria não encontrada: " + idCategoria);
                }
                g.addCategoria(categoria);
            }
        }

        return toResponse(g);
    }

    @Transactional
    public List<CategoriaDTO> listarCategoriasDoGrupo(Long idGrupo) {
        Grupo g = buscarPorId(idGrupo);
        return categoriasDoGrupo(g);
    }

    @Transactional
    public List<Long> listarIdsCategoriasDoGrupo(Long idGrupo) {
        Grupo g = buscarPorId(idGrupo);
        if (g.getCategorias() == null) return List.of();
        return g.getCategorias().stream()
                .map(gc -> gc != null && gc.getCategoria() != null ? gc.getCategoria().getId() : null)
                .filter(id -> id != null)
                .distinct()
                .toList();
    }

    @Transactional
    public List<Long> adicionarCategoriaNoGrupo(Long idGrupo, Long idCategoria) {
        if (idCategoria == null) throw new BadRequestException("idCategoria é obrigatório.");
        Grupo g = buscarPorId(idGrupo);

        Categoria categoria = categoriaRepository.findById(idCategoria);
        if (categoria == null) throw new NotFoundException("Categoria não encontrada: " + idCategoria);

        g.addCategoria(categoria);
        return listarIdsCategoriasDoGrupo(idGrupo);
    }

    @Transactional
    public List<Long> removerCategoriaDoGrupo(Long idGrupo, Long idCategoria) {
        if (idCategoria == null) throw new BadRequestException("idCategoria é obrigatório.");
        Grupo g = buscarPorId(idGrupo);
        g.removeCategoria(idCategoria);
        return listarIdsCategoriasDoGrupo(idGrupo);
    }

    @Transactional
    public List<GrupoResumoResponse> listar() {
        return grupoRepository.listAll()
                .stream()
                .map(this::toResumo)
                .toList();
    }

    /**
     * Lista os grupos em que o usuário (id) é membro ativo.
     */
    @Transactional
    public List<GrupoResumoResponse> listarGruposDoUsuario(Long idUsuario) {
        if (idUsuario == null) throw new BadRequestException("idUsuario é obrigatório");

        List<MembroGrupo> membros = membroGrupoRepository.list(
                "usuario.id = ?1 and status = com.findyteam.domain.enums.StatusMembroGrupo.ATIVO",
                idUsuario
        );

        return membros.stream()
                .map(MembroGrupo::getGrupo)
                .filter(g -> g != null)
                .distinct()
                .map(this::toResumo)
                .toList();
    }

    @Transactional
    public PagedResponse<GrupoResumoResponse> listarPaginado(int page, int size) {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;

        var query = grupoRepository.findAll();
        long total = query.count();
        List<Grupo> grupos = query.page(Page.of(page, size)).list();

        PagedResponse<GrupoResumoResponse> resp = new PagedResponse<>();
        resp.page = page;
        resp.size = size;
        resp.total = total;
        resp.items = grupos.stream().map(this::toResumo).toList();
        return resp;
    }

    public Grupo buscarPorId(Long id) {
        Grupo g = grupoRepository.findById(id);
        if (g == null) throw new NotFoundException("Grupo não encontrado: " + id);
        return g;
    }

    private GrupoResponse toResponse(Grupo g) {
        GrupoResponse dto = new GrupoResponse();
        dto.id = g.getId();
        dto.nome = g.getNome();
        dto.descricao = g.getDescricao();
        dto.publico = g.isPublico();
        dto.urlAvatar = g.getUrlAvatar();
        dto.idDono = (g.getDono() != null ? g.getDono().getId() : null);
        dto.idsCategorias = idsCategoriasDoGrupo(g);
        dto.categorias = categoriasDoGrupo(g);
        return dto;
    }

    private GrupoResumoResponse toResumo(Grupo g) {
        GrupoResumoResponse dto = new GrupoResumoResponse();
        dto.id = g.getId();
        dto.nome = g.getNome();
        dto.descricao = g.getDescricao();
        dto.publico = g.isPublico();
        dto.urlAvatar = g.getUrlAvatar();
        dto.idsCategorias = idsCategoriasDoGrupo(g);
        dto.categorias = categoriasDoGrupo(g);
        return dto;
    }

    private List<Long> idsCategoriasDoGrupo(Grupo g) {
        if (g.getCategorias() == null) return List.of();
        return g.getCategorias().stream()
                .map(gc -> gc != null && gc.getCategoria() != null ? gc.getCategoria().getId() : null)
                .filter(id -> id != null)
                .distinct()
                .toList();
    }

    private List<CategoriaDTO> categoriasDoGrupo(Grupo g) {
        if (g.getCategorias() == null) return List.of();
        return g.getCategorias().stream()
                .map(gc -> gc != null ? gc.getCategoria() : null)
                .filter(c -> c != null)
                .filter(distinctById())
                .map(this::toCategoriaDTO)
                .toList();
    }

    private java.util.function.Predicate<Categoria> distinctById() {
        java.util.Set<Long> ids = new java.util.HashSet<>();
        return categoria -> categoria.getId() != null && ids.add(categoria.getId());
    }

    private CategoriaDTO toCategoriaDTO(Categoria categoria) {
        CategoriaDTO dto = new CategoriaDTO();
        dto.id = categoria.getId();
        dto.nome = categoria.getNome();
        dto.ativo = categoria.isAtivo();
        return dto;
    }
}
