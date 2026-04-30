package com.findyteam.domain.repository;

import com.findyteam.domain.MembroGrupo;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MembroGrupoRepository implements PanacheRepository<MembroGrupo> {
}
