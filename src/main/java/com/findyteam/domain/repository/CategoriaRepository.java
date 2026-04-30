package com.findyteam.domain.repository;

import com.findyteam.domain.Categoria;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class CategoriaRepository implements PanacheRepository<Categoria> {

    public List<Categoria> listar(Boolean ativo) {
        if (ativo == null) {
            return listAll();
        }
        return find("ativo", ativo).list();
    }

    public Categoria findByNomeIgnoreCase(String nome) {
        if (nome == null) return null;
        return find("lower(nome) = lower(?1)", nome.trim()).firstResult();
    }
}
