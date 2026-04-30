package com.findyteam.rest.dto;

import java.util.List;

public class CriarGrupoRequest {
    public String nome;
    public String descricao;
    public Boolean publico;
    public String urlAvatar;

    /** IDs das categorias/jogos do grupo. */
    public List<Long> idsCategorias;
}
