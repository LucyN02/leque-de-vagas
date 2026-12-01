package lequedevagas.demo.service;

import lequedevagas.demo.dto.vaga.VagaRequisicaoDTO;
import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.exception.CampoInvalidoException;
import lequedevagas.demo.exception.RecursoNaoEncontradoException;
import lequedevagas.demo.model.Empresa;
import lequedevagas.demo.model.Tecnologia;
import lequedevagas.demo.model.Vaga;
import lequedevagas.demo.repository.EmpresaRepository;
import lequedevagas.demo.repository.TecnologiaRepository;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Service

public class VagaService {

    private final VagaRepository vagaRepository;
    private final EmpresaRepository empresaRepository;
    private final TecnologiaRepository tecnologiaRepository;

    public VagaService(VagaRepository vagaRepository, EmpresaRepository empresaRepository, TecnologiaRepository tecnologiaRepository) {
        this.vagaRepository = vagaRepository;
        this.empresaRepository = empresaRepository;
        this.tecnologiaRepository = tecnologiaRepository;
    }

    public List<VagaRespostaDTO> listarTodas() {
        return vagaRepository.findAll().stream()
                .map(VagaRespostaDTO::fromModel)
                .toList();
    }

    public VagaRespostaDTO buscarPorId(Long id) {

        Vaga vaga = vagaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Vaga com ID " + id + " não encontrada"));
        return VagaRespostaDTO.fromModel(vaga);

    }

    public VagaRespostaDTO criar(VagaRequisicaoDTO dto) {
        Vaga vaga = new Vaga(
                dto.titulo(),
                dto.descricao(),
                dto.area(),
                dto.senioridade(),
                dto.local(),
                dto.aceitaIniciante(),
                buscarEmpresaPorSlug(dto.empresaSlug())
        );

        return VagaRespostaDTO.fromModel(vagaRepository.save(vaga));
    }

    @Transactional
    public Optional<VagaRespostaDTO> atualizar(Long id, VagaRequisicaoDTO dto) {
        return vagaRepository.findById(id).map(vagaExistente -> {
            vagaExistente.atualizarDados(
                dto.titulo(),
                dto.descricao(),
                dto.area(),
                dto.senioridade(),
                dto.local(),
                Boolean.TRUE.equals(dto.aceitaIniciante()),
                    buscarEmpresaPorSlug(dto.empresaSlug()));
            vagaExistente.atualizarTecnologias(buscarTecnologiasPorNomes(dto.tecnologias()));
            return VagaRespostaDTO.fromModel(vagaExistente);
        });
    }

    public void deletar(Long id) {
        if (!vagaRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Vaga com ID " + id + " não encontrada");
        }
        vagaRepository.deleteById(id);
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

