package com.estoque.estoque.prontuario.repository;

import com.estoque.estoque.prontuario.model.EspecialidadeModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EspecialidadeRepository extends JpaRepository<EspecialidadeModel, Long> {

    // Para autocomplete/consulta por nome (case-insensitive)
    Page<EspecialidadeModel> findByDescricaoContainingIgnoreCase(String q, Pageable pageable);

    // Para resolver nome -> id (create via nome)
    Optional<EspecialidadeModel> findByDescricaoIgnoreCase(String descricao);

    // Para listar tudo já ordenado (quando q estiver vazio)
    Page<EspecialidadeModel> findAllByOrderByDescricaoAsc(Pageable pageable);
}
