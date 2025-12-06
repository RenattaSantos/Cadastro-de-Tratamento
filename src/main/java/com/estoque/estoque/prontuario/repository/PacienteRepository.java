package com.estoque.estoque.prontuario.repository;

import com.estoque.estoque.prontuario.model.PacienteModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PacienteRepository extends JpaRepository<PacienteModel, Long> {

    // começa com (para digitação incremental)
    Page<PacienteModel> findByPessoaFis_Pessoa_NomePessoaStartingWithIgnoreCase(
            String prefix,
            Pageable pageable
    );

    // contém (fallback)
    Page<PacienteModel> findByPessoaFis_Pessoa_NomePessoaContainingIgnoreCase(
            String termo,
            Pageable pageable
    );
}
