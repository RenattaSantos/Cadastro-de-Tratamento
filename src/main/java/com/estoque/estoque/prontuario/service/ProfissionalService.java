package com.estoque.estoque.prontuario.service;

import com.estoque.estoque.prontuario.dto.ProfissionalDTO;
import com.estoque.estoque.prontuario.model.ProfissionalModel;
import com.estoque.estoque.prontuario.repository.ProfissionalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ProfissionalService {

    private final ProfissionalRepository profissionalRepository;

    // private final ProfiEspecRepository profiEspecRepository;
    //
    // 🔒 AJUSTE: o filtro por psicologia (IDESPEC = 3) foi removido por enquanto.
    // Vamos deixar esse trecho como histórico, MAS SEM USAR:
    //
    // private Page<ProfissionalModel> filtrarSomentePsicologia(Pageable pageable, String prefix, String q) {
    //     // Aqui ficaria a lógica para buscar apenas profissionais com IDESPEC = 3
    //     // usando a tabela PROFI_ESPEC.
    // }

    private ProfissionalDTO toDto(ProfissionalModel m) {
        String nome = null;
        if (m.getPessoaFis() != null && m.getPessoaFis().getPessoa() != null) {
            nome = m.getPessoaFis().getPessoa().getNomePessoa();
        }
        return new ProfissionalDTO(m.getId(), nome);
    }

    public Page<ProfissionalDTO> autocomplete(Pageable pageable, String prefix, String q) {
        Page<ProfissionalModel> page;

        if (prefix != null && !prefix.isBlank()) {
            page = profissionalRepository
                    .findByPessoaFis_Pessoa_NomePessoaStartingWithIgnoreCase(prefix, pageable);
        } else if (q != null && !q.isBlank()) {
            page = profissionalRepository
                    .findByPessoaFis_Pessoa_NomePessoaContainingIgnoreCase(q, pageable);
        } else {
            page = profissionalRepository.findAll(pageable);
        }

        return page.map(this::toDto);
    }
}
