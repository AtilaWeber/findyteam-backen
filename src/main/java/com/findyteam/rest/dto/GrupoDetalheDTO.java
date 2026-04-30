package com.findyteam.rest.dto;

import java.time.LocalDateTime;

/**
 * DTO de detalhes de grupo.
 */
public class GrupoDetalheDTO extends GrupoResumoDTO {
    public Long donoId;
    public LocalDateTime criadoEm;
}
