package lequedevagas.demo.service;

import lequedevagas.demo.dto.PaginaDTO;
import lequedevagas.demo.dto.vaga.VagaRequisicaoDTO;
import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.exception.CampoInvalidoException;
import lequedevagas.demo.exception.RecursoNaoEncontradoException;
import lequedevagas.demo.model.Empresa;
import lequedevagas.demo.model.Tecnologia;
import lequedevagas.demo.model.Vaga;
import lequedevagas.demo.repository.CandidaturaRepository;
import lequedevagas.demo.repository.EmpresaRepository;
import lequedevagas.demo.repository.TecnologiaRepository;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Service
public class VagaService {

    public static final int TAMANHO_MAXIMO_PAGINA = 20;

    private static final Set<String> CAMPOS_ORDENAVEIS = new TreeSet<>(Set.of(
            "id", "titulo", "area", "senioridade", "local", "aceitaIniciante", "publicadaEm"));

    private final VagaRepository vagaRepository;
    private final EmpresaRepository empresaRepository;
    private final TecnologiaRepository tecnologiaRepository;
    private final CandidaturaRepository candidaturaRepository;

    public VagaService(VagaRepository vagaRepository,
                       EmpresaRepository empresaRepository,
                       TecnologiaRepository tecnologiaRepository,
                       CandidaturaRepository candidaturaRepository) {
        this.vagaRepository = vagaRepository;
        this.empresaRepository = empresaRepository;
        this.tecnologiaRepository = tecnologiaRepository;
        this.candidaturaRepository = candidaturaRepository;
    }

    @Transactional(readOnly = true)
    public PaginaDTO<VagaRespostaDTO> listar(int pagina, int tamanho, String ordenacao) {
        if (pagina < 0) {
            throw new CampoInvalidoException("page", "a página não pode ser negativa");
        }
        if (tamanho < 1) {
            throw new CampoInvalidoException("size", "o tamanho da página deve ser pelo menos 1");
        }
        int tamanhoFinal = Math.min(tamanho, TAMANHO_MAXIMO_PAGINA);
        Pageable pageable = PageRequest.of(pagina, tamanhoFinal, montarOrdenacao(ordenacao));
        return PaginaDTO.de(vagaRepository.findAll(pageable).map(VagaRespostaDTO::fromModel));
    }

    @Transactional(readOnly = true)
    public VagaRespostaDTO buscarPorId(Long id) {
        return VagaRespostaDTO.fromModel(carregar(id));
    }

    @Transactional
    public VagaRespostaDTO criar(VagaRequisicaoDTO dto) {
        // Resolve empresa e tecnologias antes de gravar: se alguma não existir, nada vai ao banco.
        Empresa empresa = buscarEmpresaPorSlug(dto.empresaSlug());
        Set<Tecnologia> tecnologias = buscarTecnologiasPorNomes(dto.tecnologias());

        Vaga vaga = new Vaga(
                dto.titulo(),
                dto.descricao(),
                dto.area(),
                dto.senioridade(),
                dto.local(),
                Boolean.TRUE.equals(dto.aceitaIniciante()),
                empresa
        );
        vaga.atualizarTecnologias(tecnologias);

        return VagaRespostaDTO.fromModel(vagaRepository.save(vaga));
    }

    // Sem save(): a vaga está gerenciada dentro da transação, e o Hibernate
    // gera o UPDATE sozinho no commit (dirty checking) — ele aparece no log.
    @Transactional
    public VagaRespostaDTO atualizar(Long id, VagaRequisicaoDTO dto) {
        Vaga vaga = carregar(id);
        Empresa empresa = buscarEmpresaPorSlug(dto.empresaSlug());
        Set<Tecnologia> tecnologias = buscarTecnologiasPorNomes(dto.tecnologias());

        vaga.atualizarDados(
                dto.titulo(),
                dto.descricao(),
                dto.area(),
                dto.senioridade(),
                dto.local(),
                Boolean.TRUE.equals(dto.aceitaIniciante()),
                empresa);
        vaga.atualizarTecnologias(tecnologias);
        return VagaRespostaDTO.fromModel(vaga);
    }

    // Apagar a vaga leva junto as candidaturas para ela (senão a foreign key impede).
    @Transactional
    public void deletar(Long id) {
        Vaga vaga = carregar(id);
        candidaturaRepository.apagarTodasCandidaturasDaVaga(id);
        vagaRepository.delete(vaga);
    }

    private Vaga carregar(Long id) {
        return vagaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vaga com ID " + id + " não encontrada"));
    }

    private Sort montarOrdenacao(String ordenacao) {
        if (ordenacao == null || ordenacao.isBlank()) {
            return Sort.by("id");
        }
        String[] partes = ordenacao.split(",");
        String campo = partes[0].strip();
        if (!CAMPOS_ORDENAVEIS.contains(campo)) {
            throw new CampoInvalidoException("sort",
                    "não é possível ordenar por '" + campo + "'. Campos aceitos: " + String.join(", ", CAMPOS_ORDENAVEIS));
        }
        Sort.Direction direcao = Sort.Direction.ASC;
        if (partes.length > 1 && !partes[1].isBlank()) {
            String textoDirecao = partes[1].strip();
            direcao = Sort.Direction.fromOptionalString(textoDirecao)
                    .orElseThrow(() -> new CampoInvalidoException("sort",
                            "direção '" + textoDirecao + "' inválida. Use asc ou desc"));
        }
        return Sort.by(direcao, campo);
    }

    private Empresa buscarEmpresaPorSlug(String slug) {
        return empresaRepository.findBySlug(slug)
                .orElseThrow(() -> new CampoInvalidoException("empresaSlug", "não existe empresa com o slug " + slug));
    }

    private Set<Tecnologia> buscarTecnologiasPorNomes(List<String> nomes) {
        if (nomes == null) {
            return Set.of();
        }
        return nomes.stream()
                .map(String::strip)
                .map(nome -> tecnologiaRepository.findByNomeIgnoreCase(nome)
                        .orElseThrow(() -> new CampoInvalidoException("tecnologias", "não existe a tecnologia " + nome)))
                .collect(Collectors.toSet());
    }
}
