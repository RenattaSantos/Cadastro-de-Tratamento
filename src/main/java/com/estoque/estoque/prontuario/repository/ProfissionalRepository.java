package com.estoque.estoque.prontuario.repository;

import com.estoque.estoque.prontuario.model.ProfissionalModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfissionalRepository extends JpaRepository<ProfissionalModel, Long> {

    // 🔹 Métodos antigos (se ainda forem usados em outro lugar, permanecem)
    Page<ProfissionalModel> findByPessoaFis_Pessoa_NomePessoaStartingWithIgnoreCase(
            String prefix,
            Pageable pageable
    );

    Page<ProfissionalModel> findByPessoaFis_Pessoa_NomePessoaContainingIgnoreCase(
            String termo,
            Pageable pageable
    );

    // 🔹 NOVOS: sempre filtrando pela especialidade (ID_ESPEC)
    // Lista todos os profissionais de uma especialidade
    Page<ProfissionalModel> findDistinctByEspecialidades_Id(
            Long idEspec,
            Pageable pageable
    );

    // Autocomplete com prefixo, filtrando pela especialidade
    Page<ProfissionalModel> findDistinctByEspecialidades_IdAndPessoaFis_Pessoa_NomePessoaStartingWithIgnoreCase(
            Long idEspec,
            String prefix,
            Pageable pageable
    );

    // Autocomplete contendo, filtrando pela especialidade
    Page<ProfissionalModel> findDistinctByEspecialidades_IdAndPessoaFis_Pessoa_NomePessoaContainingIgnoreCase(
            Long idEspec,
            String termo,
            Pageable pageable
    );
}
