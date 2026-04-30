package com.findyteam.domain;

import com.findyteam.domain.enums.PapelMembroGrupo;
import com.findyteam.domain.enums.StatusMembroGrupo;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "membros_grupo",
       uniqueConstraints = @UniqueConstraint(columnNames = { "id_grupo", "id_usuario" }))
public class MembroGrupo extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_grupo", nullable = false)
    private Grupo grupo;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "papel", nullable = false)
    private PapelMembroGrupo papel = PapelMembroGrupo.MEMBRO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusMembroGrupo status = StatusMembroGrupo.ATIVO;

    @Column(name = "entrou_em", nullable = false)
    private LocalDateTime entrouEm;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public PapelMembroGrupo getPapel() {
        return papel;
    }

    public void setPapel(PapelMembroGrupo papel) {
        this.papel = papel;
    }

    public StatusMembroGrupo getStatus() {
        return status;
    }

    public void setStatus(StatusMembroGrupo status) {
        this.status = status;
    }

    public LocalDateTime getEntrouEm() {
        return entrouEm;
    }

    public void setEntrouEm(LocalDateTime entrouEm) {
        this.entrouEm = entrouEm;
    }
}
