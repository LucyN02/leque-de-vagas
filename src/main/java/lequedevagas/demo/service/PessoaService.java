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
    public List<PessoaRespostaDTO> listar() {
        return pessoaRepository.findAll(Sort.by("id")).stream()
                .map(PessoaRespostaDTO::fromModel)
                .toList();
    }

    @Transactional(readOnly = true)
    public PessoaRespostaDTO buscarPorId(Long id) {
        return PessoaRespostaDTO.fromModel(carregar(id));
    }

    @Transactional
    public PessoaRespostaDTO criar(PessoaRequisicaoDTO entrada) {
        if (pessoaRepository.existsByEmailIgnoreCase(entrada.email())) {
            throw new EmailJaCadastradoException("Já existe uma pessoa com o e-mail " + entrada.email());
        }
        Pessoa nova = new Pessoa(
                entrada.nome(), entrada.email(), entrada.areaInteresse(), entrada.senioridade());
        return PessoaRespostaDTO.fromModel(pessoaRepository.save(nova));
    }

    // Sem save(): dirty checking gera o UPDATE no commit.
    @Transactional
    public PessoaRespostaDTO atualizar(Long id, PessoaRequisicaoDTO entrada) {
        Pessoa pessoa = carregar(id);
        if (pessoaRepository.existsByEmailIgnoreCaseAndIdNot(entrada.email(), id)) {
            throw new EmailJaCadastradoException("Já existe uma pessoa com o e-mail " + entrada.email());
        }
        pessoa.trocarDados(entrada.nome(), entrada.email(), entrada.areaInteresse(), entrada.senioridade());
        return PessoaRespostaDTO.fromModel(pessoa);
    }

    // Apagar a pessoa leva junto as candidaturas dela, na mesma transação.
    @Transactional
    public void apagar(Long id) {
        Pessoa pessoa = carregar(id);
        candidaturaRepository.apagarTodasCandidaturasDaPessoa(id);
        pessoaRepository.delete(pessoa);
    }

    private Pessoa carregar(Long id) {
        return pessoaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pessoa com ID " + id + " não encontrada"));
    }
}
