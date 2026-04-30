package com.findyteam.domain.repository;

import com.findyteam.domain.GrupoCategoria;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GrupoCategoriaRepository implements PanacheRepository<GrupoCategoria> {
}
