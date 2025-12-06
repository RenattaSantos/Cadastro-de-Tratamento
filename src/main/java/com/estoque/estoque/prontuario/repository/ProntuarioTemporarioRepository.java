package com.estoque.estoque.prontuario.repository;

import com.estoque.estoque.prontuario.model.ProntuarioTemporarioModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;

public interface ProntuarioTemporarioRepository extends JpaRepository<ProntuarioTemporarioModel, Long> {

    // Filtros por FKs (paginados) usando os relacionamentos corretos
    Page<ProntuarioTemporarioModel> findByPaciente_IdPaciente(Long idPaciente, Pageable pageable);

    Page<ProntuarioTemporarioModel> findByProfissional_Id(Long idProfissio, Pageable pageable);

    Page<ProntuarioTemporarioModel> findByEspecialidade_Id(Long idEspec, Pageable pageable);

    Page<ProntuarioTemporarioModel> findByIdProced(Long idProced, Pageable pageable);

    // Intervalo de datas
    Page<ProntuarioTemporarioModel> findByDataProcedBetween(LocalDate inicio, LocalDate fim, Pageable pageable);

    // Busca textual
    Page<ProntuarioTemporarioModel> findByDescrProntuContainingIgnoreCase(String termo, Pageable pageable);

    // Combinações mais comuns
    Page<ProntuarioTemporarioModel> findByPaciente_IdPacienteAndDataProcedBetween(
            Long idPaciente, LocalDate inicio, LocalDate fim, Pageable pageable
    );

    Page<ProntuarioTemporarioModel> findByPaciente_IdPacienteAndDescrProntuContainingIgnoreCase(
            Long idPaciente, String termo, Pageable pageable
    );

}
