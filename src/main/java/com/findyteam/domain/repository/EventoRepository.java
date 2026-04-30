package com.findyteam.domain.repository;

import com.findyteam.domain.Evento;
import com.findyteam.domain.enums.TipoEvento;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class EventoRepository implements PanacheRepository<Evento> {

    public List<Evento> listarProximos(TipoEvento tipo, Long grupoId, int limite) {
        return find(
                "tipo = ?1 and grupo.id = ?2 and dataHoraInicio >= ?3 order by dataHoraInicio asc",
                tipo, grupoId, LocalDateTime.now()
        ).page(Page.ofSize(limite)).list();
    }

    public List<Evento> listarParticipando(Long idUsuario, TipoEvento tipo, boolean futuros, int limite) {
        LocalDateTime agora = LocalDateTime.now();
        String base = "select e from Evento e join ParticipanteEvento pe on pe.evento = e "
                + "where pe.usuario.id = ?1 and e.tipo = ?2";
        if (futuros) {
            base += " and e.dataHoraInicio >= ?3";
            var q = find(base + " order by e.dataHoraInicio asc", idUsuario, tipo, agora);
            if (limite > 0) q.page(Page.ofSize(limite));
            return q.list();
        }
        var q = find(base + " order by e.dataHoraInicio asc", idUsuario, tipo);
        if (limite > 0) q.page(Page.ofSize(limite));
        return q.list();
    }

    public List<Evento> listarDisponiveis(Long idUsuario, TipoEvento tipo, boolean futuros, int limite) {
        LocalDateTime agora = LocalDateTime.now();
        String base = "select e from Evento e "
                + "where e.tipo = ?2 "
                + "and e.grupo.id in (select mg.grupo.id from MembroGrupo mg "
                + "where mg.usuario.id = ?1 and mg.status = com.findyteam.domain.enums.StatusMembroGrupo.ATIVO) "
                + "and e.id not in (select pe.evento.id from ParticipanteEvento pe where pe.usuario.id = ?1)";
        if (futuros) {
            base += " and e.dataHoraInicio >= ?3";
            var q = find(base + " order by e.dataHoraInicio asc", idUsuario, tipo, agora);
            if (limite > 0) q.page(Page.ofSize(limite));
            return q.list();
        }
        var q = find(base + " order by e.dataHoraInicio asc", idUsuario, tipo);
        if (limite > 0) q.page(Page.ofSize(limite));
        return q.list();
    }
}
