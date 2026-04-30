package com.findyteam.domain.pk;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

/**
 * PK composta para categorias_subcategorias.
 *
 * (id_categoria, subcategoria)
 */
@Embeddable
public class CategoriaSubcategoriaId implements Serializable {

    @Column(name = "id_categoria")
    private Long categoriaId;

    @Column(name = "subcategoria", nullable = false, length = 100)
    private String subcategoria;

    public CategoriaSubcategoriaId() {}

    public CategoriaSubcategoriaId(Long categoriaId, String subcategoria) {
        this.categoriaId = categoriaId;
        this.subcategoria = subcategoria;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public void setCategoriaId(Long categoriaId) {
        this.categoriaId = categoriaId;
    }

    public String getSubcategoria() {
        return subcategoria;
    }

    public void setSubcategoria(String subcategoria) {
        this.subcategoria = subcategoria;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CategoriaSubcategoriaId that = (CategoriaSubcategoriaId) o;
        return Objects.equals(categoriaId, that.categoriaId) && Objects.equals(subcategoria, that.subcategoria);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categoriaId, subcategoria);
    }
}
