package com.estoque.estoque.prontuario.service;

import com.estoque.estoque.prontuario.dto.PacienteDTO;
import com.estoque.estoque.prontuario.model.PacienteModel;
import com.estoque.estoque.prontuario.repository.PacienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PacienteService {

    private final PacienteRepository repo;

    public Page<PacienteDTO> autocomplete(Pageable pageable, String prefix, String q) {

        String term =
                (prefix != null && !prefix.isBlank()) ? prefix.trim()
                        : (q != null && !q.isBlank()) ? q.trim()
                        : null;

        if (term == null || term.isEmpty()) {
            return Page.empty(pageable);
        }

        Page<PacienteModel> page =
                repo.findByPessoaFis_Pessoa_NomePessoaStartingWithIgnoreCase(term, pageable);

        if (page.isEmpty()) {
            page = repo.findByPessoaFis_Pessoa_NomePessoaContainingIgnoreCase(term, pageable);
        }

        return page.map(p -> new PacienteDTO(
                p.getIdPaciente(), // ✅ agora é o ID correto (PK da tabela PACIENTE)
                (p.getPessoaFis() != null && p.getPessoaFis().getPessoa() != null)
                        ? p.getPessoaFis().getPessoa().getNomePessoa()
                        : null,
                null // CPF - podemos ligar depois via tabela DOCUMENTO
        ));
    }
}
