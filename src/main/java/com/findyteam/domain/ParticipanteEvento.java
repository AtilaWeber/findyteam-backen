package com.findyteam.domain;

import com.findyteam.domain.enums.StatusParticipante;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "participantes_evento",
       uniqueConstraints = @UniqueConstraint(columnNames = { "id_evento", "id_usuario" }))
public class ParticipanteEvento extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_evento", nullable = false)
    private Evento evento;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusParticipante status = StatusParticipante.CONFIRMADO;

    @Column(name = "rotulo_time", length = 50)
    private String rotuloTime;

    @Column(name = "pontuacao")
    private Integer pontuacao;

    @Column(name = "checkin_em")
    private LocalDateTime checkinEm;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Evento getEvento() {
        return evento;
    }

    public void setEvento(Evento evento) {
        this.evento = evento;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public StatusParticipante getStatus() {
        return status;
    }

    public void setStatus(StatusParticipante status) {
        this.status = status;
    }

    public String getRotuloTime() {
        return rotuloTime;
    }

    public void setRotuloTime(String rotuloTime) {
        this.rotuloTime = rotuloTime;
    }

    public Integer getPontuacao() {
        return pontuacao;
    }

    public void setPontuacao(Integer pontuacao) {
        this.pontuacao = pontuacao;
    }

    public LocalDateTime getCheckinEm() {
        return checkinEm;
    }

    public void setCheckinEm(LocalDateTime checkinEm) {
        this.checkinEm = checkinEm;
    }
}
