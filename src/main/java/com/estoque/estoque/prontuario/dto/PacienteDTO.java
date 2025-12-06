package com.estoque.estoque.prontuario.dto;

public record PacienteDTO(
        Long idPaciente,
        String nomePaciente,
        String cpf // opcional para mostrar no dropdown
) {}
