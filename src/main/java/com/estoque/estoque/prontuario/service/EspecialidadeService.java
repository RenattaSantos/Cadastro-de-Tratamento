package com.estoque.estoque.prontuario.service;

import com.estoque.estoque.prontuario.dto.EspecialidadeDTO;
import com.estoque.estoque.prontuario.model.EspecialidadeModel;
import com.estoque.estoque.prontuario.repository.EspecialidadeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EspecialidadeService {

    private final EspecialidadeRepository repo;

    public Page<EspecialidadeDTO> list(Pageable pageable, String q) {
        var termo = (q == null || q.isBlank()) ? null : q.trim();

        Page<EspecialidadeModel> page = (termo == null)
                ? repo.findAllByOrderByDescricaoAsc(pageable)
                : repo.findByDescricaoContainingIgnoreCase(termo, pageable);

        return page.map(e -> new EspecialidadeDTO(
                e.getId(),
                e.getCode(),       // agora String (CHAR(2) no banco)
                e.getDescricao()
        ));
    }
}
