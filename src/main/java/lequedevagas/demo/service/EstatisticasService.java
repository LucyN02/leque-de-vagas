package lequedevagas.demo.service;

import lequedevagas.demo.dto.estatistica.ContagemDTO;
import lequedevagas.demo.dto.estatistica.EstatisticasRespostaDTO;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstatisticasService {

    private final VagaRepository vagaRepository;

    public EstatisticasService(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

    @Transactional(readOnly = true)
    public EstatisticasRespostaDTO resumo() {
        return new EstatisticasRespostaDTO(
                vagaRepository.count(),
                vagaRepository.countByAceitaInicianteTrue(),
                comoMapa(vagaRepository.contarPorArea()),
                comoMapa(vagaRepository.contarPorSenioridade()),
                comoMapa(vagaRepository.contarPorEmpresa())
        );
    }

    // LinkedHashMap: as chaves saem na ordem do "order by" da consulta.
    private Map<String, Long> comoMapa(List<ContagemDTO> contagens) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        contagens.forEach(c -> mapa.put(c.chave(), c.total()));
        return mapa;
    }
}
