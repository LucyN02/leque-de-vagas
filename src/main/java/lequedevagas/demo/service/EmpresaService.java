package lequedevagas.demo.service;

import lequedevagas.demo.dto.empresa.EmpresaRequisicaoDTO;
import lequedevagas.demo.dto.empresa.EmpresaRespostaDTO;
import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.exception.RecursoEmUsoException;
import lequedevagas.demo.exception.RecursoJaExisteException;
import lequedevagas.demo.model.Empresa;
import lequedevagas.demo.repository.EmpresaRepository;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class EmpresaService {

    private final EmpresaRepository empresaRepository;
    private final VagaRepository vagaRepository;

    public EmpresaService(EmpresaRepository repositorio, VagaRepository vagas) {
        this.empresaRepository = repositorio;
        this.vagaRepository = vagas;
    }

    public List<EmpresaRespostaDTO> listar(String nome) {
        List<Empresa> empresas = nome == null
                ? empresaRepository.findAll(Sort.by("nome"))
                : empresaRepository.findByNomeContainingIgnoreCaseOrderByNome(nome);
        return empresas.stream()
                .map(EmpresaRespostaDTO::fromModel)
                .toList();
    }

    public Optional<EmpresaRespostaDTO> buscarPorSlug(String slug) {
        return empresaRepository.findBySlug(slug).map(EmpresaRespostaDTO::fromModel);
    }

    public EmpresaRespostaDTO criar(EmpresaRequisicaoDTO entrada) {
        if (empresaRepository.findBySlug(entrada.slug()).isPresent()) {
            throw new RecursoJaExisteException("Empresa", entrada.slug());
        }
        Empresa nova = new Empresa(
                entrada.nome(), entrada.slug(), entrada.site(), entrada.descricao());
        return EmpresaRespostaDTO.fromModel(empresaRepository.save(nova));
    }

    public Optional<List<VagaRespostaDTO>> vagasPorSlug(String slug) {
        if (empresaRepository.findBySlug(slug).isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(vagaRepository.findByEmpresaSlugOrderById(slug).stream()
                .map(VagaRespostaDTO::fromModel)
                .toList());
    }

    public boolean apagar(String slug) {
        return empresaRepository.findBySlug(slug)
                .map(e -> {
                    long total = vagaRepository.countByEmpresaSlug(slug);
                    if (total > 0) {
                        throw new RecursoEmUsoException("A empresa " + slug + " tem " + total
                                + " vaga(s). Apague ou mova as vagas antes.");
                    }
                    empresaRepository.delete(e);
                    return true;
                })
                .orElse(false);
    }
}