package com.findyteam.domain;

import com.findyteam.domain.enums.EscopoEnquete;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "enquetes")
public class Enquete extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "escopo")
    private EscopoEnquete escopo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_grupo")
    private Grupo grupo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_evento")
    private Evento evento;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_criador", nullable = false)
    private Usuario criador;

    @Column(name = "pergunta", nullable = false, length = 255)
    private String pergunta;

    @Column(name = "permite_multipla", nullable = false)
    private boolean permiteMultipla;

    @Column(name = "expira_em")
    private LocalDateTime expiraEm;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EscopoEnquete getEscopo() {
        return escopo;
    }

    public void setEscopo(EscopoEnquete escopo) {
        this.escopo = escopo;
    }

    public Grupo getGrupo() {
        return grupo;
    }

    public void setGrupo(Grupo grupo) {
        this.grupo = grupo;
    }

    public Evento getEvento() {
        return evento;
    }

    public void setEvento(Evento evento) {
        this.evento = evento;
    }

    public Usuario getCriador() {
        return criador;
    }

    public void setCriador(Usuario criador) {
        this.criador = criador;
    }

    public String getPergunta() {
        return pergunta;
    }

    public void setPergunta(String pergunta) {
        this.pergunta = pergunta;
    }

    public boolean isPermiteMultipla() {
        return permiteMultipla;
    }

    public void setPermiteMultipla(boolean permiteMultipla) {
        this.permiteMultipla = permiteMultipla;
    }

    public LocalDateTime getExpiraEm() {
        return expiraEm;
    }

    public void setExpiraEm(LocalDateTime expiraEm) {
        this.expiraEm = expiraEm;
    }
}
