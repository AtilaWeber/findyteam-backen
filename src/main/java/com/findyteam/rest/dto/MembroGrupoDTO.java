package com.findyteam.rest.dto;

import java.time.LocalDateTime;

/**
 * DTO de saída de membro do grupo.
 */
public class MembroGrupoDTO {
    public Long id;
    public Long usuarioId;
    public String nomeUsuario;
    public String papel;
    public String status;
    public LocalDateTime entrouEm;
}
