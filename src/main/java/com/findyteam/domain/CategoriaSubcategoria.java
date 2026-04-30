package com.findyteam.domain;

import com.findyteam.domain.pk.CategoriaSubcategoriaId;
import jakarta.persistence.*;

/**
 * Relação de subcategorias (tags/variações) de uma Categoria.
 *
 * Tabela: public.categorias_subcategorias
 */
@Entity
@Table(name = "categorias_subcategorias")
public class CategoriaSubcategoria extends EntidadeAuditavel {

    @EmbeddedId
    private CategoriaSubcategoriaId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("categoriaId")
    @JoinColumn(name = "id_categoria", nullable = false)
    private Categoria categoria;

    public CategoriaSubcategoriaId getId() {
        return id;
    }

    public void setId(CategoriaSubcategoriaId id) {
        this.id = id;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public void setCategoria(Categoria categoria) {
        this.categoria = categoria;
    }

    /** Atalho: subcategoria (string). */
    @Transient
    public String getSubcategoria() {
        return id != null ? id.getSubcategoria() : null;
    }
}
