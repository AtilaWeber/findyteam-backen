package com.findyteam.rest.dto;

/**
 * DTO resumo de grupo.
 */
public class GrupoResumoDTO {
    public Long id;
    public String nome;
    public String descricao;
    public Boolean publico;
    public String urlAvatar;
    public Integer totalMembros;
    public java.util.List<String> categoriasPrincipais;
}
