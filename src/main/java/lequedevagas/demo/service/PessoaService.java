package lequedevagas.demo.service;

import lequedevagas.demo.dto.pessoa.PessoaRequisicaoDTO;
import lequedevagas.demo.dto.pessoa.PessoaRespostaDTO;
import lequedevagas.demo.exception.EmailJaCadastradoException;
import lequedevagas.demo.exception.RecursoNaoEncontradoException;
import lequedevagas.demo.model.Pessoa;
import lequedevagas.demo.repository.CandidaturaRepository;
import lequedevagas.demo.repository.PessoaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PessoaService {

    private final PessoaRepository pessoaRepository;
    private final CandidaturaRepository candidaturaRepository;

    public PessoaService(PessoaRepository pessoaRepository, CandidaturaRepository candidaturaRepository) {
        this.pessoaRepository = pessoaRepository;
        this.candidaturaRepository = candidaturaRepository;
    }

    @Transactional(readOnly = true)
    public List<PessoaRespostaDTO> listarTodas() {
        return pessoaRepository.findAll(Sort.by("id")).stream()
                .map(PessoaRespostaDTO::fromModel)
                .toList();
    }

    @Transactional(readOnly = true)
    public PessoaRespostaDTO buscarPorId(Long id) {
        return PessoaRespostaDTO.fromModel(buscarOuFalhar(id));
    }

    @Transactional
    public PessoaRespostaDTO criar(PessoaRequisicaoDTO dto) {
        if (pessoaRepository.existsByEmailIgnoreCase(dto.email())) {
            throw new EmailJaCadastradoException("Já existe uma pessoa cadastrada com este e-mail");
        }

        Pessoa pessoa = new Pessoa(dto.nome(), dto.email(), dto.area(), dto.senioridade());
        return PessoaRespostaDTO.fromModel(pessoaRepository.save(pessoa));
    }

    // Não chama save: dentro da transação o Hibernate percebe a mudança
    // e grava o update sozinho (dirty checking).
    @Transactional
    public PessoaRespostaDTO atualizar(Long id, PessoaRequisicaoDTO dto) {
        Pessoa pessoa = buscarOuFalhar(id);

        if (pessoaRepository.existsByEmailIgnoreCaseAndIdNot(dto.email(), id)) {
            throw new EmailJaCadastradoException("Já existe outra pessoa cadastrada com este e-mail");
        }

        pessoa.atualizarDados(dto.nome(), dto.email(), dto.area(), dto.senioridade());
        return PessoaRespostaDTO.fromModel(pessoa);
    }

    // Apagar a pessoa leva as candidaturas dela junto. As duas coisas
    // acontecem ou não acontecem: por isso o @Transactional.
    @Transactional
    public void deletar(Long id) {
        if (!pessoaRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Pessoa com ID " + id + " não encontrada");
        }
        candidaturaRepository.apagarTodasDaPessoa(id);
        pessoaRepository.deleteById(id);
    }

    private Pessoa buscarOuFalhar(Long id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa com ID " + id + " não encontrada"));
    }
}
