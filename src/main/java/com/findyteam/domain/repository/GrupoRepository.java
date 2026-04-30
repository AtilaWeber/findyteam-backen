package com.findyteam.domain.repository;

import com.findyteam.domain.Grupo;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GrupoRepository implements PanacheRepository<Grupo> {
}
