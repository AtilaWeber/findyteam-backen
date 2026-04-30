package com.findyteam.rest.dto;

import java.time.LocalDateTime;

public class EventoResponse {
    public Long id;

    /** Opcional: pode ser null para evento desacoplado. */
    public Long idGrupo;

    /** Id da categoria/jogo (pode ser null). */
    public Long idCategoria;

    public String titulo;
    public String descricao;
    public String localTexto;
    public LocalDateTime dataHoraInicio;
    public LocalDateTime dataHoraFim;
    public Integer maxJogadores;
    public boolean publico;
    public String status;
    public String tipo;
}
