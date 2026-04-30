package com.findyteam.domain.repository;

import com.findyteam.domain.CategoriaSubcategoria;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class CategoriaSubcategoriaRepository implements PanacheRepository<CategoriaSubcategoria> {

    public List<CategoriaSubcategoria> listarTudo() {
        return listAll();
    }

    public List<CategoriaSubcategoria> listarPorCategoria(Long idCategoria) {
        if (idCategoria == null) return List.of();
        return find("id.categoriaId", idCategoria).list();
    }
}
