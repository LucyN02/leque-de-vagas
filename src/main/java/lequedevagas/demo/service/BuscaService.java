package lequedevagas.demo.service;

import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.repository.VagaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BuscaService {

    private final VagaRepository vagaRepository;

    public BuscaService(VagaRepository vagaRepository) {
        this.vagaRepository = vagaRepository;
    }

//    public List<VagaRespostaDTO> buscar(String area, String senioridade, Boolean aceitaIniciante,
//                                        String empresa, String tecnologia) {
//        return vagaRepository.buscar(area, senioridade, aceitaIniciante, empresa, tecnologia).stream()
//                .map(VagaRespostaDTO::fromModel)
//                .toList();
//    }


    public List<VagaRespostaDTO> buscar(
            String area,
            String senioridade,
            Boolean aceitaIniciante,
            String empresa,
            String tecnologia
    ) {
        return vagaRepository.buscar(
                        area,
                        senioridade,
                        aceitaIniciante,
                        empresa,
                        tecnologia
                ).stream()
                .map(VagaRespostaDTO::fromModel)
                .toList();
    }
}