package com.estoque.estoque.prontuario.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "PRONTUARIO_TEMPORARIO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProntuarioTemporarioModel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IDPRONTU_TEMP") // ajuste se o nome do ID for outro
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ID_PACIENTE", nullable = false)
    private PacienteModel paciente;

    @ManyToOne
    @JoinColumn(name = "ID_PROFISSIO", nullable = false)
    private ProfissionalModel profissional;

    @ManyToOne
    @JoinColumn(name = "ID_ESPEC", nullable = false)
    private EspecialidadeModel especialidade;

    @Column(name = "ID_PROCED", nullable = false)
    private Long idProced;

    @Column(name = "DATAPROCED", nullable = false)
    private LocalDate dataProced;

    @Column(name = "DESCRPRONTU", nullable = false, columnDefinition = "TEXT")
    private String descrProntu;

    @Column(name = "LINKPROCED", length = 255)
    private String linkProced;

    /**
     * Campo no banco é numérico (TINYINT).
     * Convenção:
     * 1 = NAO (padrão)
     * 2 = SIM
     */
    @Column(name = "AUTOPACVISU", nullable = false)
    private Integer autoPacVisu;

    @Column(name = "STATUS_APROVACAO", nullable = false, length = 20)
    private String statusAprovacao;

    @ManyToOne
    @JoinColumn(name = "ID_SUPERVISOR")
    private ProfissionalModel supervisor;

    @Column(name = "DATA_DECISAO")
    private LocalDateTime dataDecisao;

    @Column(name = "MOTIVO_REPROVACAO", length = 255)
    private String motivoReprovacao;
}
