package lequedevagas.demo.dto.busca;

import java.util.Map;

public record EstatisticaRespostaDTO(
        int totalDeVagas,
        long aceitamIniciante,
        Map<String, Long> porArea,
        Map<String, Long> porSenioridade
) {}
