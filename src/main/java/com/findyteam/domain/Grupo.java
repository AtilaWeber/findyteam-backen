package com.findyteam.domain;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "grupos")
public class Grupo extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    @Column(name = "descricao")
    private String descricao;

    @Column(name = "publico", nullable = false)
    private boolean publico = true;

    @Column(name = "url_avatar")
    private String urlAvatar;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_dono", nullable = false)
    private Usuario dono;

    /** Categorias que o grupo aceita (ligação N:N via tabela grupos_categorias). */
    @OneToMany(mappedBy = "grupo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GrupoCategoria> categorias = new ArrayList<>();

    // ===== getters/setters =====

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public boolean isPublico() {
        return publico;
    }

    public void setPublico(boolean publico) {
        this.publico = publico;
    }

    public String getUrlAvatar() {
        return urlAvatar;
    }

    public void setUrlAvatar(String urlAvatar) {
        this.urlAvatar = urlAvatar;
    }

    public Usuario getDono() {
        return dono;
    }

    public void setDono(Usuario dono) {
        this.dono = dono;
    }

    public List<GrupoCategoria> getCategorias() {
        return categorias;
    }

    public void setCategorias(List<GrupoCategoria> categorias) {
        this.categorias = categorias;
    }

    // utilitários

    public void addCategoria(Categoria categoria) {
        if (categoria == null) return;
        if (this.categorias == null) this.categorias = new ArrayList<>();

        boolean exists = this.categorias.stream().anyMatch(gc -> gc != null && gc.getCategoria() != null
                && categoria.getId() != null
                && categoria.getId().equals(gc.getCategoria().getId()));
        if (exists) return;

        GrupoCategoria gc = new GrupoCategoria();
        gc.setGrupo(this);
        gc.setCategoria(categoria);
        this.categorias.add(gc);
    }

    public void clearCategorias() {
        if (this.categorias != null) this.categorias.clear();
    }

    public void removeCategoria(Long idCategoria) {
        if (idCategoria == null || this.categorias == null) return;
        this.categorias.removeIf(gc -> gc != null && gc.getCategoria() != null && idCategoria.equals(gc.getCategoria().getId()));
    }
}
