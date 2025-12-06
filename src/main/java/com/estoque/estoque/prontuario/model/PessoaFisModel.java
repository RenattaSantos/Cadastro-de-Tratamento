package com.estoque.estoque.prontuario.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "PESSOAFIS")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PessoaFisModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDPESSOAFIS")
    private Long id;

    @Column(name = "ID_DOCUMENTO", nullable = false)
    private Long idDocumento;

    @Column(name = "ID_PESSOA", nullable = false)
    private Long idPessoa;

    // Relação com PESSOA para pegar o nome
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "ID_PESSOA",              // coluna em PESSOAFIS
            referencedColumnName = "IDPESSOA", // coluna em PESSOA
            insertable = false,
            updatable = false
    )
    private PessoaModel pessoa;
}
