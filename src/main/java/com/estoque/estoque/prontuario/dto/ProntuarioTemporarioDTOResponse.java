package com.estoque.estoque.prontuario.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProntuarioTemporarioDTOResponse(
        Long id,
        Long idPaciente,
        String nomePaciente,
        Long idProfissio,
        Long idEspec,
        String nomeEspecialidade,
        Long idProced,
        LocalDate dataProced,
        String descrProntu,
        String autoPacVisu,
        String statusAprovacao,
        Long idSupervisor,
        String nomeSupervisor,
        LocalDateTime dataDecisao,
        String motivoReprovacao
) {
}
