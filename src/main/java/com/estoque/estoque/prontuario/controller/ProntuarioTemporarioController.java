package com.estoque.estoque.prontuario.controller;

import com.estoque.estoque.prontuario.dto.ProntuarioTemporarioDTOCreate;
import com.estoque.estoque.prontuario.dto.ProntuarioTemporarioDTOResponse;
import com.estoque.estoque.prontuario.dto.ProntuarioTemporarioDTOUpdate;
import com.estoque.estoque.prontuario.service.ProntuarioTemporarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prontuarios-temporarios")
@RequiredArgsConstructor
public class ProntuarioTemporarioController {

    private final ProntuarioTemporarioService service;

    // --------------------------------------------------------------------
    // LISTAR (com filtro opcional por profissional)
    // Exemplo:
    //   GET /api/prontuarios-temporarios?size=50
    //   GET /api/prontuarios-temporarios?idProfissio=10&size=50
    // --------------------------------------------------------------------
    @GetMapping
    public Page<ProntuarioTemporarioDTOResponse> listar(
            Pageable pageable,
            @RequestParam(required = false) Long idProfissio
    ) {
        return service.listar(pageable, idProfissio);
    }

    // --------------------------------------------------------------------
    // GET BY ID
    // --------------------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<ProntuarioTemporarioDTOResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(service.getById(id));
    }

    // --------------------------------------------------------------------
    // CREATE
    // --------------------------------------------------------------------
    @PostMapping
    public ResponseEntity<ProntuarioTemporarioDTOResponse> create(
            @RequestBody ProntuarioTemporarioDTOCreate dto
    ) {
        return ResponseEntity.ok(service.create(dto));
    }

    // --------------------------------------------------------------------
    // UPDATE
    // --------------------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<ProntuarioTemporarioDTOResponse> update(
            @PathVariable Long id,
            @RequestBody ProntuarioTemporarioDTOUpdate dto
    ) {
        return ResponseEntity.ok(service.update(id, dto));
    }
}
