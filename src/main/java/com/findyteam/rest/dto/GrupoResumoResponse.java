package com.findyteam.rest.dto;

import java.util.List;

public class GrupoResumoResponse {
    public Long id;
    public String nome;
    public String descricao;
    public boolean publico;
    public String urlAvatar;

    /** Categorias do grupo por ID. */
    public List<Long> idsCategorias;

    /** Categorias/jogos do grupo. */
    public List<CategoriaDTO> categorias;
}
