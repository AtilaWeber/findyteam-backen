package com.findyteam.domain.service;

import java.util.List;

import org.eclipse.microprofile.jwt.JsonWebToken;

import com.findyteam.domain.Categoria;
import com.findyteam.domain.Evento;
import com.findyteam.domain.Grupo;
import com.findyteam.domain.ParticipanteEvento;
import com.findyteam.domain.Usuario;
import com.findyteam.domain.enums.TipoEvento;
import com.findyteam.domain.repository.CategoriaRepository;
import com.findyteam.domain.repository.EventoRepository;
import com.findyteam.domain.repository.GrupoRepository;
import com.findyteam.domain.repository.ParticipanteEventoRepository;
import com.findyteam.domain.repository.UsuarioRepository;
import com.findyteam.rest.dto.CriarEventoRequest;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotAuthorizedException;
import jakarta.ws.rs.NotFoundException;

@ApplicationScoped
public class EventoService {

    @Inject EventoRepository eventoRepository;
    @Inject GrupoRepository grupoRepository;
    @Inject CategoriaRepository categoriaRepository;
    @Inject UsuarioRepository usuarioRepository;
    @Inject ParticipanteEventoRepository participanteEventoRepository;

    @Inject JsonWebToken jwt;

    @Transactional
    public Evento criar(CriarEventoRequest req, TipoEvento tipo) {
        if (req == null) throw new BadRequestException("Body é obrigatório");
        if (req.titulo == null || req.titulo.isBlank()) throw new BadRequestException("titulo é obrigatório");
        if (req.dataHoraInicio == null) throw new BadRequestException("dataHoraInicio é obrigatório");

        // grupo é opcional (evento pode ser desacoplado)
        Grupo grupo = null;
        if (req.idGrupo != null) {
            grupo = grupoRepository.findById(req.idGrupo);
            if (grupo == null) throw new NotFoundException("Grupo não encontrado: " + req.idGrupo);
        }

        Long idCategoria = req.idCategoria;
        Categoria categoria = null;
        if (idCategoria != null) {
            categoria = categoriaRepository.findById(idCategoria);
            if (categoria == null) throw new NotFoundException("Categoria não encontrada: " + idCategoria);
        }

        Long userId = getUserIdFromToken();
        Usuario criador = usuarioRepository.findById(userId);
        if (criador == null) throw new NotFoundException("Usuário não encontrado para o token (id): " + userId);

        Evento e = new Evento();
        e.setGrupo(grupo);
        e.setCategoria(categoria);
        e.setTitulo(req.titulo);
        e.setDescricao(req.descricao);
        e.setLocalTexto(req.localTexto);
        e.setDataHoraInicio(req.dataHoraInicio);
        e.setDataHoraFim(req.dataHoraFim);
        e.setMaxJogadores(req.maxJogadores);
        e.setPublico(req.publico != null && req.publico);
        e.setCriador(criador);
        e.setTipo(tipo);

        eventoRepository.persist(e);
        return e;
    }

    public List<Evento> listarProximos(TipoEvento tipo, Long grupoId, int limite) {
        if (grupoId == null) throw new BadRequestException("grupoId é obrigatório");
        if (limite <= 0) limite = 3;
        return eventoRepository.listarProximos(tipo, grupoId, limite);
    }

    // ================== PARTICIPAÇÃO ==================

    @Transactional
    public ParticipanteEvento participar(Long idEvento) {
        if (idEvento == null) throw new BadRequestException("idEvento é obrigatório");

        Evento evento = eventoRepository.findById(idEvento);
        if (evento == null) throw new NotFoundException("Evento não encontrado: " + idEvento);

        Long userId = getUserIdFromToken();
        Usuario usuario = usuarioRepository.findById(userId);
        if (usuario == null) throw new NotFoundException("Usuário não encontrado para o token (id): " + userId);

        ParticipanteEvento existente = participanteEventoRepository.find(
                "evento.id = ?1 and usuario.id = ?2", idEvento, userId
        ).firstResult();
        if (existente != null) {
            return existente; // idempotente
        }

        ParticipanteEvento pe = new ParticipanteEvento();
        pe.setEvento(evento);
        pe.setUsuario(usuario);
        participanteEventoRepository.persist(pe);
        return pe;
    }

    @Transactional
    public void sair(Long idEvento) {
        if (idEvento == null) throw new BadRequestException("idEvento é obrigatório");

        Long userId = getUserIdFromToken();
        ParticipanteEvento existente = participanteEventoRepository.find(
                "evento.id = ?1 and usuario.id = ?2", idEvento, userId
        ).firstResult();

        if (existente != null) {
            participanteEventoRepository.delete(existente);
        }
    }

    public List<Evento> listarParticipando(TipoEvento tipo, boolean futuros, int limite) {
        Long userId = getUserIdFromToken();
        return eventoRepository.listarParticipando(userId, tipo, futuros, limite);
    }

    public List<Evento> listarDisponiveis(TipoEvento tipo, boolean futuros, int limite) {
        Long userId = getUserIdFromToken();
        return eventoRepository.listarDisponiveis(userId, tipo, futuros, limite);
    }

    private Long getUserIdFromToken() {
        if (jwt == null) throw new NotAuthorizedException("JWT não disponível");

        Object idClaim = jwt.getClaim("id");
        if (idClaim != null) {
            return Long.valueOf(String.valueOf(idClaim));
        }

        String sub = jwt.getSubject();
        if (sub != null && !sub.isBlank()) {
            return Long.valueOf(sub);
        }

        throw new NotAuthorizedException("Token sem 'id' e sem 'sub'");
    }
}
