package com.findyteam.rest.dto;

import java.time.LocalDateTime;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

public class EventoDTO {

    @Schema(readOnly = true)
    public Long id;

    public Long idGrupo;
    public Long idCategoria;

    public String titulo;
    public String descricao;
    public String localTexto;

    public LocalDateTime dataHoraInicio;
    public LocalDateTime dataHoraFim;

    public Integer maxJogadores;
    public boolean publico;

    @Schema(readOnly = true)
    public String status;

    @Schema(readOnly = true)
    public String tipo;
}
