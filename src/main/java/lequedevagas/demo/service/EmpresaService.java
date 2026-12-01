package lequedevagas.demo.service;

import lequedevagas.demo.dto.empresa.EmpresaRequisicaoDTO;
import lequedevagas.demo.dto.empresa.EmpresaRespostaDTO;
import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.exception.RecursoEmUsoException;
import lequedevagas.demo.exception.RecursoJaExisteException;
import lequedevagas.demo.exception.RecursoNaoEncontradoException;
import lequedevagas.demo.model.Empresa;
import lequedevagas.demo.repository.EmpresaRepository;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class EmpresaService {

    private final EmpresaRepository empresaRepository;
    private final VagaRepository vagaRepository;

    public EmpresaService(EmpresaRepository empresaRepository, VagaRepository vagaRepository) {
        this.empresaRepository = empresaRepository;
        this.vagaRepository = vagaRepository;
    }

    @Transactional(readOnly = true)
    public List<EmpresaRespostaDTO> listar(String nome) {
        List<Empresa> empresas = (nome == null || nome.isBlank())
                ? empresaRepository.findAll(Sort.by("nome"))
                : empresaRepository.findByNomeContainingIgnoreCaseOrderByNome(nome.strip());
        return empresas.stream()
                .map(EmpresaRespostaDTO::fromModel)
                .toList();
    }

    @Transactional(readOnly = true)
    public EmpresaRespostaDTO buscar(String idOuSlug) {
        return EmpresaRespostaDTO.fromModel(carregar(idOuSlug));
    }

    @Transactional
    public EmpresaRespostaDTO criar(EmpresaRequisicaoDTO entrada) {
        if (empresaRepository.existsBySlug(entrada.slug())) {
            throw new RecursoJaExisteException("Empresa com slug", entrada.slug());
        }
        Empresa nova = new Empresa(entrada.nome(), entrada.slug(), entrada.site(), entrada.descricao());
        return EmpresaRespostaDTO.fromModel(empresaRepository.save(nova));
    }

    // Sem save(): dirty checking gera o UPDATE no commit.
    @Transactional
    public EmpresaRespostaDTO atualizar(String idOuSlug, EmpresaRequisicaoDTO entrada) {
        Empresa empresa = carregar(idOuSlug);
        boolean trocouSlug = !empresa.getSlug().equals(entrada.slug());
        if (trocouSlug && empresaRepository.existsBySlug(entrada.slug())) {
            throw new RecursoJaExisteException("Empresa com slug", entrada.slug());
        }
        empresa.atualizarDados(entrada.nome(), entrada.slug(), entrada.site(), entrada.descricao());
        return EmpresaRespostaDTO.fromModel(empresa);
    }

    // Dois selects: um para a empresa, outro para as vagas (com empresa e tecnologias no join).
    @Transactional(readOnly = true)
    public List<VagaRespostaDTO> vagasDaEmpresa(String idOuSlug) {
        Empresa empresa = carregar(idOuSlug);
        return vagaRepository.findByEmpresaSlugOrderById(empresa.getSlug()).stream()
                .map(VagaRespostaDTO::fromModel)
                .toList();
    }

    @Transactional
    public void apagar(String idOuSlug) {
        Empresa empresa = carregar(idOuSlug);
        long total = vagaRepository.countByEmpresaSlug(empresa.getSlug());
        if (total > 0) {
            throw new RecursoEmUsoException("A empresa " + empresa.getSlug() + " tem " + total
                    + " vaga(s). Apague ou mova as vagas antes.");
        }
        empresaRepository.delete(empresa);
    }

    // A URL aceita o id numérico (/empresas/1) ou o slug (/empresas/aurora-tech).
    private Empresa carregar(String idOuSlug) {
        boolean ehId = !idOuSlug.isEmpty() && idOuSlug.length() <= 18
                && idOuSlug.chars().allMatch(Character::isDigit);
        if (ehId) {
            Long id = Long.parseLong(idOuSlug);
            return empresaRepository.findById(id)
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa com ID " + id + " não encontrada"));
        }
        return empresaRepository.findBySlug(idOuSlug)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Empresa com slug " + idOuSlug + " não encontrada"));
    }
}
