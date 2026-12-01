package lequedevagas.demo.service;

import lequedevagas.demo.dto.candidatura.CandidaturaLoteRequisicaoDTO;
import lequedevagas.demo.dto.candidatura.CandidaturaRequisicaoDTO;
import lequedevagas.demo.dto.candidatura.CandidaturaRespostaDTO;
import lequedevagas.demo.exception.CampoInvalidoException;
import lequedevagas.demo.exception.ConflitoException;
import lequedevagas.demo.exception.RecursoNaoEncontradoException;
import lequedevagas.demo.model.Candidatura;
import lequedevagas.demo.model.Pessoa;
import lequedevagas.demo.model.Vaga;
import lequedevagas.demo.repository.CandidaturaRepository;
import lequedevagas.demo.repository.PessoaRepository;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CandidaturaService {

    private final CandidaturaRepository candidaturaRepository;
    private final PessoaRepository pessoaRepository;
    private final VagaRepository vagaRepository;

    public CandidaturaService(
            CandidaturaRepository candidaturaRepository,
            PessoaRepository pessoaRepository,
            VagaRepository vagaRepository
    ) {
        this.candidaturaRepository = candidaturaRepository;
        this.pessoaRepository = pessoaRepository;
        this.vagaRepository = vagaRepository;
    }

    @Transactional(readOnly = true)
    public List<CandidaturaRespostaDTO> listarDaPessoa(Long pessoaId) {
        if (!pessoaRepository.existsById(pessoaId)) {
            throw pessoaNaoEncontrada(pessoaId);
        }
        return candidaturaRepository.findByPessoaIdOrderById(pessoaId).stream()
                .map(CandidaturaRespostaDTO::fromModel)
                .toList();
    }

    @Transactional
    public CandidaturaRespostaDTO candidatar(Long pessoaId, CandidaturaRequisicaoDTO dto) {
        Pessoa pessoa = buscarPessoa(pessoaId);

        Vaga vaga = vagaRepository.findById(dto.vagaId())
                .orElseThrow(() -> new CampoInvalidoException("vagaId", "não existe a vaga " + dto.vagaId()));

        verificarSeJaSeCandidatou(pessoaId, vaga.getId());

        Candidatura candidatura = candidaturaRepository.save(new Candidatura(pessoa, vaga));
        return CandidaturaRespostaDTO.fromModel(candidatura);
    }

    // Lote "tudo ou nada": primeiro confere TODAS as vagas; só depois grava.
    // Se qualquer uma falhar (vaga que não existe, candidatura repetida),
    // a exceção desfaz a transação e nenhuma candidatura é gravada.
    @Transactional
    public List<CandidaturaRespostaDTO> candidatarEmLote(Long pessoaId, CandidaturaLoteRequisicaoDTO dto) {
        Pessoa pessoa = buscarPessoa(pessoaId);

        // LinkedHashSet: tira ids repetidos e mantém a ordem em que vieram.
        Set<Long> vagaIds = new LinkedHashSet<>(dto.vagaIds());

        Map<Long, Vaga> vagasPorId = vagaRepository.findAllById(vagaIds).stream()
                .collect(Collectors.toMap(Vaga::getId, vaga -> vaga));

        List<Candidatura> novas = new ArrayList<>();
        for (Long vagaId : vagaIds) {
            Vaga vaga = vagasPorId.get(vagaId);
            if (vaga == null) {
                throw new CampoInvalidoException("vagaIds", "não existe a vaga " + vagaId);
            }
            verificarSeJaSeCandidatou(pessoaId, vagaId);
            novas.add(new Candidatura(pessoa, vaga));
        }

        return candidaturaRepository.saveAll(novas).stream()
                .map(CandidaturaRespostaDTO::fromModel)
                .toList();
    }

    @Transactional
    public void cancelar(Long pessoaId, Long candidaturaId) {
        Candidatura candidatura = candidaturaRepository.findByIdAndPessoaId(candidaturaId, pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Candidatura com ID " + candidaturaId + " não encontrada para a pessoa " + pessoaId));
        candidaturaRepository.delete(candidatura);
    }

    private Pessoa buscarPessoa(Long pessoaId) {
        return pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> pessoaNaoEncontrada(pessoaId));
    }

    private RecursoNaoEncontradoException pessoaNaoEncontrada(Long pessoaId) {
        return new RecursoNaoEncontradoException("Pessoa com ID " + pessoaId + " não encontrada");
    }

    private void verificarSeJaSeCandidatou(Long pessoaId, Long vagaId) {
        if (candidaturaRepository.existsByPessoaIdAndVagaId(pessoaId, vagaId)) {
            throw new ConflitoException("A pessoa " + pessoaId + " já se candidatou à vaga " + vagaId);
        }
    }
}
