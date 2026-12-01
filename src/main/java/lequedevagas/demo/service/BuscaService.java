package lequedevagas.demo.service;

import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BuscaService {
    private final VagaRepository vagaRepository;

    public BuscaService(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

    // Todos os filtros vão no "where" de um select só. Filtro vazio conta como "sem filtro".
    @Transactional(readOnly = true)
    public List<VagaRespostaDTO> buscar(String area, String senioridade, Boolean aceitaIniciante,
                                        String empresa, String tecnologia) {
        return vagaRepository.buscar(
                        semVazio(area), semVazio(senioridade), aceitaIniciante, semVazio(empresa), semVazio(tecnologia))
                .stream()
                .map(VagaRespostaDTO::fromModel)
                .toList();
    }

    private String semVazio(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.strip();
    }
}
