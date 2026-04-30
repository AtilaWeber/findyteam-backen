package com.findyteam.rest.dto;

import java.time.LocalDateTime;

public class CriarEventoRequest {
    /** Opcional: evento pode estar desacoplado de grupos. */
    public Long idGrupo;

    /** Categoria/jogo do evento (opcional). */
    public Long idCategoria;

    public String titulo;
    public String descricao;
    public String localTexto;
    public LocalDateTime dataHoraInicio;
    public LocalDateTime dataHoraFim;
    public Integer maxJogadores;
    public Boolean publico;
}
