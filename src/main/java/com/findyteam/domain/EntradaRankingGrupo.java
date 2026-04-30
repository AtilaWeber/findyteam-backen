package com.findyteam.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "entradas_ranking_grupo",
       uniqueConstraints = @UniqueConstraint(columnNames = { "id_ranking", "id_usuario" }))
public class EntradaRankingGrupo extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_ranking", nullable = false)
    private RankingGrupo ranking;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(name = "pontos", nullable = false)
    private int pontos;

    @Column(name = "jogos", nullable = false)
    private int jogos;

    @Column(name = "vitorias", nullable = false)
    private int vitorias;

    @Column(name = "empates", nullable = false)
    private int empates;

    @Column(name = "derrotas", nullable = false)
    private int derrotas;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RankingGrupo getRanking() {
        return ranking;
    }

    public void setRanking(RankingGrupo ranking) {
        this.ranking = ranking;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public int getPontos() {
        return pontos;
    }

    public void setPontos(int pontos) {
        this.pontos = pontos;
    }

    public int getJogos() {
        return jogos;
    }

    public void setJogos(int jogos) {
        this.jogos = jogos;
    }

    public int getVitorias() {
        return vitorias;
    }

    public void setVitorias(int vitorias) {
        this.vitorias = vitorias;
    }

    public int getEmpates() {
        return empates;
    }

    public void setEmpates(int empates) {
        this.empates = empates;
    }

    public int getDerrotas() {
        return derrotas;
    }

    public void setDerrotas(int derrotas) {
        this.derrotas = derrotas;
    }
}
