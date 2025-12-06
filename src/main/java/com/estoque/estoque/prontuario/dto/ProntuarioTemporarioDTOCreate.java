package com.estoque.estoque.prontuario.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ProntuarioTemporarioDTOCreate(

        @NotNull
        Long idPaciente,

        @NotNull
        Long idProfissio,

        @NotNull
        Long idEspec,

        @NotNull
        Long idProced,

        @NotNull
        @PastOrPresent(message = "A data do procedimento não pode ser futura.")
        LocalDate dataProced,

        @NotBlank
        String descrProntu,

        // "SIM" ou "NAO" (aceitaremos também "S"/"N" e converteremos no service)
        String autoPacVisu,

        // opcional, apenas para exibição
        String nomeEspecialidade
) {}
