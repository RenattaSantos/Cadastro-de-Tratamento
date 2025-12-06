package com.estoque.estoque.prontuario.repository;

import com.estoque.estoque.prontuario.model.ProfiEspecModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProfiEspecRepository extends JpaRepository<ProfiEspecModel, Long> {

    // todos os vínculos de uma especialidade
    List<ProfiEspecModel> findByEspecialidade_Id(Long idEspec);
}
