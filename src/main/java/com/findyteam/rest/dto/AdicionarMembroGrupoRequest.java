package com.findyteam.rest.dto;

/**
 * DTO de entrada para adicionar membro em grupo.
 */
public class AdicionarMembroGrupoRequest {
    public Long idUsuario;
    public String papel; // ADMIN ou MEMBRO
}
