package com.estoque.estoque.prontuario.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "PACIENTE")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PacienteModel {

    // IDPACIENTE - PK (INT AUTO_INCREMENT)
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDPACIENTE")
    private Long idPaciente;

    // ID_DOCUMENTO - FK para DOCUMENTO / PESSOAFIS
    @Column(name = "ID_DOCUMENTO", nullable = false)
    private Long idDocumento;

    // RGPACIENTE - RG DO PACIENTE (VARCHAR 15 UNIQUE)
    @Column(name = "RGPACIENTE", nullable = false, length = 15)
    private String rgPaciente;

    // Relação para poder pesquisar por nome via PESSOAFIS -> PESSOA
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "ID_DOCUMENTO",              // coluna em PACIENTE
            referencedColumnName = "ID_DOCUMENTO", // coluna em PESSOAFIS
            insertable = false,
            updatable = false
    )
    private PessoaFisModel pessoaFis;
}
