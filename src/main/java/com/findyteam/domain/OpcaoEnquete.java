package com.findyteam.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "opcoes_enquete")
public class OpcaoEnquete extends EntidadeAuditavel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "id_enquete", nullable = false)
    private Enquete enquete;

    @Column(name = "texto_opcao", nullable = false, length = 255)
    private String textoOpcao;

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

    public String getTextoOpcao() {
        return textoOpcao;
    }

    public void setTextoOpcao(String textoOpcao) {
        this.textoOpcao = textoOpcao;
    }
}
