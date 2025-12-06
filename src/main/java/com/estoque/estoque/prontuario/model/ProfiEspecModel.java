package com.estoque.estoque.prontuario.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "PROFI_ESPEC")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProfiEspecModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDPROFI_ESPEC")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ID_PROFISSIO", nullable = false)
    private ProfissionalModel profissional;

    @ManyToOne
    @JoinColumn(name = "ID_ESPEC", nullable = false)
    private EspecialidadeModel especialidade;
}
