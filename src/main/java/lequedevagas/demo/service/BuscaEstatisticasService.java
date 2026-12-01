package lequedevagas.demo.service;

import lequedevagas.demo.dto.busca.EstatisticaRespostaDTO;
import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.model.Vaga;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Frente 4 · a única sem recurso próprio: ela consulta o que a frente 1 guarda.
 * O filtro ainda é Java: o findAll() traz a tabela inteira e o stream joga
 * fora o que não serve. Esta semana mede isso; o conserto é a aula 08.
 */
@Service
public class BuscaEstatisticasService {

    private final VagaRepository vagaRepository;

    public BuscaEstatisticasService(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

    public EstatisticaRespostaDTO calcularEstatisticas() {
        List<Vaga> todas = vagaRepository.findAll();
        Map<String, Long> porArea = todas.stream()
                .collect(Collectors.groupingBy(Vaga::getArea, LinkedHashMap::new, Collectors.counting()));
        Map<String, Long> porSenioridade = todas.stream()
                .collect(Collectors.groupingBy(Vaga::getSenioridade, LinkedHashMap::new, Collectors.counting()));

        return new EstatisticaRespostaDTO(
                todas.size(),
                todas.stream().filter(v -> Boolean.TRUE.equals(v.getAceitaIniciante())).count(),
                porArea,
                porSenioridade
        );
    }

    public List<VagaRespostaDTO> buscarVagas(String area, String senioridade, Boolean aceitaIniciante) {
        return vagaRepository.findAll().stream()
                .filter(v -> area == null || v.getArea().equalsIgnoreCase(area))
                .filter(v -> senioridade == null || v.getSenioridade().equalsIgnoreCase(senioridade))
                .filter(v -> aceitaIniciante == null || aceitaIniciante.equals(v.getAceitaIniciante()))
                .map(VagaRespostaDTO::fromModel)
                .toList();
    }
}
