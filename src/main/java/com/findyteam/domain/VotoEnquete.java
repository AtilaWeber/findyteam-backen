package com.findyteam.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "votos_enquete",
       uniqueConstraints = @UniqueConstraint(columnNames = { "id_enquete", "id_usuario", "id_opcao" }))
public class VotoEnquete extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_enquete", nullable = false)
    private Enquete enquete;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_opcao", nullable = false)
    private OpcaoEnquete opcao;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Enquete getEnquete() {
        return enquete;
    }

    public void setEnquete(Enquete enquete) {
        this.enquete = enquete;
    }

    public OpcaoEnquete getOpcao() {
        return opcao;
    }

    public void setOpcao(OpcaoEnquete opcao) {
        this.opcao = opcao;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
