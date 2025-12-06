package com.estoque.estoque.prontuario.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ESPECIALIDADE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EspecialidadeModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDESPEC")
    private Long id;

    @Column(name = "CODESPEC", nullable = false, length = 2)
    private String code;

    @Column(name = "DESCESPEC", length = 100)
    private String descricao;
}
