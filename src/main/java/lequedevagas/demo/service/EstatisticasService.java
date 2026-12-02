package lequedevagas.demo.service;

import lequedevagas.demo.dto.estatistica.ContagemDTO;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class EstatisticasService {

    private final VagaRepository vagaRepository;

    public EstatisticasService(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

    public Map<String, Object> resumo() {
        Map<String, Object> resumo = new LinkedHashMap<>();
        resumo.put("totalDeVagas", vagaRepository.count());
        resumo.put("aceitamIniciante", vagaRepository.countByAceitaInicianteTrue());
        resumo.put("porArea", comoMapa(vagaRepository.contarPorArea()));
        resumo.put("porSenioridade", comoMapa(vagaRepository.contarPorSenioridade()));
        resumo.put("porEmpresa", comoMapa(vagaRepository.contarPorEmpresa()));
        return resumo;
    }

    // LinkedHashMap: garante que as chaves saiam na mesma ordem do "order by" da consulta.
    private Map<String, Long> comoMapa(List<ContagemDTO> contagens) {
        Map<String, Long> mapa = new LinkedHashMap<>();
        contagens.forEach(c -> mapa.put(c.chave(), c.total()));
        return mapa;
    }
}