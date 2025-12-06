package com.estoque.estoque.prontuario.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "PESSOA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PessoaModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDPESSOA")
    private Long id;

    @Column(name = "ID_DOCUMENTO", nullable = false)
    private Long idDocumento;

    @Column(name = "NOMEPESSOA", nullable = false, length = 200)
    private String nomePessoa;
}
