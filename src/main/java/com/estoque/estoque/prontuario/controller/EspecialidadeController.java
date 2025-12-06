package com.estoque.estoque.prontuario;

import com.estoque.estoque.prontuario.dto.EspecialidadeDTO;
import com.estoque.estoque.prontuario.service.EspecialidadeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/especialidades")
@RequiredArgsConstructor
public class EspecialidadeController {

    private final EspecialidadeService service;

    // Ex.: /api/v1/especialidades?q=odo&page=0&size=10&sort=descricao,asc
    @GetMapping
    public Page<EspecialidadeDTO> list(Pageable pageable,
                                       @RequestParam(required = false) String q) {
        return service.list(pageable, q);
    }
}
