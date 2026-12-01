package lequedevagas.demo.service;

import lequedevagas.demo.dto.candidatura.CandidaturaRequisicaoDTO;
import lequedevagas.demo.dto.candidatura.CandidaturaRespostaDTO;
import lequedevagas.demo.dto.candidatura.LoteDeCandidaturasDTO;
import lequedevagas.demo.exception.CampoInvalidoException;
import lequedevagas.demo.exception.RecursoJaExisteException;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    public List<CandidaturaRespostaDTO> listarDa(Long pessoaId) {
        garantirQuePessoaExiste(pessoaId);
        return candidaturaRepository.findByPessoaIdOrderByCriadaEm(pessoaId).stream()
                .map(CandidaturaRespostaDTO::fromModel)
                .toList();
    }

    @Transactional
    public CandidaturaRespostaDTO candidatar(Long pessoaId, CandidaturaRequisicaoDTO entrada) {
        Pessoa pessoa = carregarPessoa(pessoaId);
        Vaga vaga = carregarVaga(entrada.vagaId(), "vagaId");
        garantirQueNaoCandidatou(pessoaId, vaga.getId());
        return CandidaturaRespostaDTO.fromModel(candidaturaRepository.save(new Candidatura(pessoa, vaga)));
    }

    // Tudo ou nada: valida o lote inteiro antes de gravar, e a transação desfaz
    // qualquer gravação se algo falhar no meio.
    @Transactional
    public List<CandidaturaRespostaDTO> candidatarEmLote(Long pessoaId, LoteDeCandidaturasDTO lote) {
        Pessoa pessoa = carregarPessoa(pessoaId);

        Set<Long> vistas = new HashSet<>();
        List<Vaga> vagas = new ArrayList<>();
        for (Long vagaId : lote.vagaIds()) {
            if (!vistas.add(vagaId)) {
                throw new CampoInvalidoException("vagaIds", "a vaga " + vagaId + " aparece mais de uma vez no lote");
            }
            Vaga vaga = carregarVaga(vagaId, "vagaIds");
            garantirQueNaoCandidatou(pessoaId, vagaId);
            vagas.add(vaga);
        }

        List<CandidaturaRespostaDTO> criadas = new ArrayList<>();
        for (Vaga vaga : vagas) {
            Candidatura salva = candidaturaRepository.save(new Candidatura(pessoa, vaga));
            criadas.add(CandidaturaRespostaDTO.fromModel(salva));
        }
        return criadas;
    }

    @Transactional
    public void desistir(Long pessoaId, Long candidaturaId) {
        Candidatura candidatura = candidaturaRepository.findByIdAndPessoaId(candidaturaId, pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Candidatura " + candidaturaId + " não encontrada para a pessoa " + pessoaId));
        candidaturaRepository.delete(candidatura);
    }

    private Pessoa carregarPessoa(Long pessoaId) {
        return pessoaRepository.findById(pessoaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa com ID " + pessoaId + " não encontrada"));
    }

    private void garantirQuePessoaExiste(Long pessoaId) {
        if (!pessoaRepository.existsById(pessoaId)) {
            throw new RecursoNaoEncontradoException("Pessoa com ID " + pessoaId + " não encontrada");
        }
    }

    private Vaga carregarVaga(Long vagaId, String campo) {
        return vagaRepository.findById(vagaId)
                .orElseThrow(() -> new CampoInvalidoException(campo, "não existe a vaga " + vagaId));
    }

    // Uma candidatura por pessoa por vaga.
    private void garantirQueNaoCandidatou(Long pessoaId, Long vagaId) {
        if (candidaturaRepository.existsByPessoaIdAndVagaId(pessoaId, vagaId)) {
            throw new RecursoJaExisteException("Candidatura da pessoa " + pessoaId + " na vaga", vagaId.toString());
        }
    }
}
