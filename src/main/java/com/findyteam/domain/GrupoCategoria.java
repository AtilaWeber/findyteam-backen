package com.findyteam.domain;

import jakarta.persistence.*;

/**
 * Ligação Grupo x Categoria.
 *
 * Tabela: public.grupos_categorias
 */
@Entity
@Table(name = "grupos_categorias",
       uniqueConstraints = @UniqueConstraint(name = "uk_grupos_categorias_grupo_categoria", columnNames = {"id_grupo", "id_categoria"}))
public class GrupoCategoria extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_grupo", nullable = false)
    private Grupo grupo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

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

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }
}
