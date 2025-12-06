package com.estoque.estoque.prontuario.controller;

import com.estoque.estoque.prontuario.dto.ProfissionalDTO;
import com.estoque.estoque.prontuario.service.ProfissionalService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profissionais")
@RequiredArgsConstructor
public class ProfissionalController {

    private final ProfissionalService service;

    // Exemplos:
    // /api/v1/profissionais?prefix=Ama&page=0&size=10
    // /api/v1/profissionais?q=mar&page=0&size=10
    @GetMapping
    public Page<ProfissionalDTO> autocomplete(
            Pageable pageable,
            @RequestParam(required = false) String prefix,
            @RequestParam(required = false) String q
    ) {
        // 🔹 Aqui já vem só psicólogos (IDESPEC = 3) por causa do service
        return service.autocomplete(pageable, prefix, q);
    }
}
