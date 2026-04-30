package com.findyteam.rest.dto;

import java.util.List;

public class GrupoResponse {
    public Long id;
    public String nome;
    public String descricao;
    public boolean publico;
    public String urlAvatar;

    public Long idDono;

    /** Categorias do grupo por ID. */
    public List<Long> idsCategorias;

    /** Categorias/jogos do grupo. */
    public List<CategoriaDTO> categorias;
}
