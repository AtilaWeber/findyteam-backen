package com.findyteam.domain.repository;

import com.findyteam.domain.ParticipanteEvento;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ParticipanteEventoRepository implements PanacheRepository<ParticipanteEvento> {
}
