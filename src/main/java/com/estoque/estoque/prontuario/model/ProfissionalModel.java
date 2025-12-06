package com.estoque.estoque.prontuario.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.Set;

@Entity
@Table(name = "PROFISSIONAL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfissionalModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDPROFISSIO")
    private Long id;

    @Column(name = "ID_DOCUMENTO", nullable = false)
    private Long idDocumento;

    // TIPOPROFI ENUM('1','2','3','4')
    @Column(name = "TIPOPROFI", nullable = false, length = 1)
    private String tipoProfi;

    // ID_SUPPROFI - supervisor
    @Column(name = "ID_SUPPROFI")
    private Long idSupProfi;

    // STATUSPROFI ENUM('1','2','3')
    @Column(name = "STATUSPROFI", length = 1)
    private String statusProfi;

    // ⚠ Campo removido porque ainda não existe na tabela PROFISSIONAL:
    // @Column(name = "IDCONSEPROFI", nullable = false)
    // private Long idConseProfi;

    // Relacionamento para pegar o nome do profissional via PESSOAFIS -> PESSOA
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "ID_DOCUMENTO",                 // em PROFISSIONAL
            referencedColumnName = "ID_DOCUMENTO", // em PESSOAFIS
            insertable = false,
            updatable = false
    )
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private PessoaFisModel pessoaFis;

    // 🔹 Especialidades do profissional (tabela de junção PROFI_ESPEC)
    @ManyToMany
    @JoinTable(
            name = "PROFI_ESPEC",
            joinColumns = @JoinColumn(name = "ID_PROFISSIO"),  // FK para PROFISSIONAL.IDPROFISSIO
            inverseJoinColumns = @JoinColumn(name = "ID_ESPEC") // FK para ESPECIALIDADE (id da entidade)
    )
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Set<EspecialidadeModel> especialidades;
}
