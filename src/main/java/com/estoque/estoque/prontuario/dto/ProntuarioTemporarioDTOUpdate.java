package com.estoque.estoque.prontuario.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ProntuarioTemporarioDTOUpdate(

        @NotNull
        @PastOrPresent(message = "A data do procedimento não pode ser futura.")
        LocalDate dataProced,

        @NotBlank
        @Size(min = 3, max = 10000)
        String descrProntu,

        // Opcional: "SIM" ou "NAO"
        String autoPacVisu,

        // Opcional: "PENDENTE", "APROVADO" ou "REPROVADO"
        String statusAprovacao,

        // Opcional: supervisor responsável
        Long idSupervisor,

        // Opcional: motivo em caso de reprovação
        String motivoReprovacao
) {}
