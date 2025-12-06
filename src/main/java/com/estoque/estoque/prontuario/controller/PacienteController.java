package com.estoque.estoque.prontuario.controller;

import com.estoque.estoque.prontuario.dto.PacienteDTO;
import com.estoque.estoque.prontuario.service.PacienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pacientes")
@RequiredArgsConstructor
public class PacienteController {

    private final PacienteService service;

    // Exemplos:
    // /api/v1/pacientes?prefix=Ama&page=0&size=10  (começa com "Ama")
    // /api/v1/pacientes?q=mar&size=10              (contém "mar")
    @GetMapping
    public Page<PacienteDTO> autocomplete(
            Pageable pageable,
            @RequestParam(required = false) String prefix,
            @RequestParam(required = false) String q
    ) {
        return service.autocomplete(pageable, prefix, q);
    }
}
