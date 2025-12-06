package com.estoque.estoque.prontuario.service;

import com.estoque.estoque.prontuario.dto.ProntuarioTemporarioDTOCreate;
import com.estoque.estoque.prontuario.dto.ProntuarioTemporarioDTOResponse;
import com.estoque.estoque.prontuario.dto.ProntuarioTemporarioDTOUpdate;
import com.estoque.estoque.prontuario.model.EspecialidadeModel;
import com.estoque.estoque.prontuario.model.PacienteModel;
import com.estoque.estoque.prontuario.model.ProfissionalModel;
import com.estoque.estoque.prontuario.model.ProntuarioTemporarioModel;
import com.estoque.estoque.prontuario.repository.EspecialidadeRepository;
import com.estoque.estoque.prontuario.repository.PacienteRepository;
import com.estoque.estoque.prontuario.repository.ProfissionalRepository;
import com.estoque.estoque.prontuario.repository.ProntuarioTemporarioRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class ProntuarioTemporarioService {

    private final ProntuarioTemporarioRepository prontuarioTemporarioRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;
    private final EspecialidadeRepository especialidadeRepository;

    // --------------------------------------------------------------------
    // AUTOPACVISU:
    //  1 = NÃO  (padrão)
    //  2 = SIM
    // --------------------------------------------------------------------

    private int mapAutoPacVisuToInt(String valor) {
        if (valor == null || valor.isBlank()) {
            return 1; // padrão = NÃO
        }

        String v = valor.trim().toUpperCase();

        // "NAO" / "NÃO" -> 1
        if (v.equals("NAO") || v.equals("NÃO") || v.equals("N") || v.equals("1")) {
            return 1; // NÃO
        }

        // "SIM" -> 2
        if (v.equals("SIM") || v.equals("S") || v.equals("2")) {
            return 2; // SIM
        }

        // qualquer coisa estranha -> NÃO (1)
        return 1;
    }

    private String mapIntToAutoPacVisu(Integer valor) {
        if (valor == null || valor == 1) {
            return "NAO";
        }
        if (valor == 2) {
            return "SIM";
        }
        return "NAO";
    }

    // --------------------------------------------------------------------
    // Mapper Entity -> DTO Response
    // --------------------------------------------------------------------

    private ProntuarioTemporarioDTOResponse toResponse(ProntuarioTemporarioModel e) {
        Long idPaciente = e.getPaciente() != null ? e.getPaciente().getIdPaciente() : null;

        String nomePaciente = null;
        if (e.getPaciente() != null
                && e.getPaciente().getPessoaFis() != null
                && e.getPaciente().getPessoaFis().getPessoa() != null) {
            nomePaciente = e.getPaciente().getPessoaFis().getPessoa().getNomePessoa();
        }

        Long idProfissio = e.getProfissional() != null ? e.getProfissional().getId() : null;

        Long idEspec = e.getEspecialidade() != null ? e.getEspecialidade().getId() : null;

        String nomeEspecialidade = e.getEspecialidade() != null
                ? e.getEspecialidade().getDescricao()
                : null;

        Long idSupervisor = e.getSupervisor() != null ? e.getSupervisor().getId() : null;

        String nomeSupervisor = null;
        if (e.getSupervisor() != null
                && e.getSupervisor().getPessoaFis() != null
                && e.getSupervisor().getPessoaFis().getPessoa() != null) {
            nomeSupervisor = e.getSupervisor().getPessoaFis().getPessoa().getNomePessoa();
        }

        return new ProntuarioTemporarioDTOResponse(
                e.getId(),
                idPaciente,
                nomePaciente,
                idProfissio,
                idEspec,
                nomeEspecialidade,
                e.getIdProced(),
                e.getDataProced(),
                e.getDescrProntu(),
                mapIntToAutoPacVisu(e.getAutoPacVisu()), // 1/2 -> "NAO"/"SIM"
                e.getStatusAprovacao(),
                idSupervisor,
                nomeSupervisor,
                e.getDataDecisao(),
                e.getMotivoReprovacao()
        );
    }

    // --------------------------------------------------------------------
    // CREATE
    // --------------------------------------------------------------------

    public ProntuarioTemporarioDTOResponse create(ProntuarioTemporarioDTOCreate dto) {

        PacienteModel paciente = pacienteRepository.findById(dto.idPaciente())
                .orElseThrow(() -> new IllegalArgumentException("Paciente não encontrado"));

        ProfissionalModel profissional = profissionalRepository.findById(dto.idProfissio())
                .orElseThrow(() -> new IllegalArgumentException("Profissional não encontrado"));

        EspecialidadeModel especialidade = especialidadeRepository.findById(dto.idEspec())
                .orElseThrow(() -> new IllegalArgumentException("Especialidade não encontrada"));

        // AUTOPACVISU:
        // - se dto.autoPacVisu() == null -> 1 (NÃO - padrão)
        int autoPacVisuInt = (dto.autoPacVisu() == null)
                ? 1
                : mapAutoPacVisuToInt(dto.autoPacVisu());

        ProntuarioTemporarioModel entity = ProntuarioTemporarioModel.builder()
                .paciente(paciente)
                .profissional(profissional)
                .especialidade(especialidade)
                .idProced(dto.idProced())
                .dataProced(dto.dataProced())
                .descrProntu(dto.descrProntu())
                .linkProced(null) // se depois for usar link, incluir no DTO
                .autoPacVisu(autoPacVisuInt)
                .statusAprovacao("PENDENTE")
                .build();

        entity = prontuarioTemporarioRepository.save(entity);
        return toResponse(entity);
    }

    // --------------------------------------------------------------------
    // UPDATE
    // --------------------------------------------------------------------

    public ProntuarioTemporarioDTOResponse update(Long id, ProntuarioTemporarioDTOUpdate dto) {

        ProntuarioTemporarioModel entity = prontuarioTemporarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prontuário não encontrado"));

        entity.setDataProced(dto.dataProced());
        entity.setDescrProntu(dto.descrProntu());

        // Atualizar AUTOPACVISU, se vier do front
        if (dto.autoPacVisu() != null) {
            entity.setAutoPacVisu(mapAutoPacVisuToInt(dto.autoPacVisu()));
        }

        // Atualizar status de aprovação
        if (dto.statusAprovacao() != null) {
            entity.setStatusAprovacao(dto.statusAprovacao());

            if (!"PENDENTE".equalsIgnoreCase(dto.statusAprovacao())) {
                entity.setDataDecisao(LocalDateTime.now());
            }
        }

        // Supervisor
        if (dto.idSupervisor() != null) {
            ProfissionalModel supervisor = profissionalRepository.findById(dto.idSupervisor())
                    .orElseThrow(() -> new IllegalArgumentException("Supervisor não encontrado"));
            entity.setSupervisor(supervisor);
        }

        // Motivo de reprovação
        if (dto.motivoReprovacao() != null) {
            entity.setMotivoReprovacao(dto.motivoReprovacao());
        }

        entity = prontuarioTemporarioRepository.save(entity);
        return toResponse(entity);
    }

    // --------------------------------------------------------------------
    // LISTAR (com filtro opcional por profissional)
    // --------------------------------------------------------------------

    public Page<ProntuarioTemporarioDTOResponse> listar(Pageable pageable, Long idProfissio) {
        Page<ProntuarioTemporarioModel> page;

        if (idProfissio != null) {
            page = prontuarioTemporarioRepository.findByProfissional_Id(idProfissio, pageable);
        } else {
            page = prontuarioTemporarioRepository.findAll(pageable);
        }

        return page.map(this::toResponse);
    }

    // --------------------------------------------------------------------
    // GET BY ID
    // --------------------------------------------------------------------

    public ProntuarioTemporarioDTOResponse getById(Long id) {
        ProntuarioTemporarioModel entity = prontuarioTemporarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Prontuário não encontrado"));
        return toResponse(entity);
    }
}
