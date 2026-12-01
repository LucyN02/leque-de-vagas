package lequedevagas.demo.dto.candidatura;

import lequedevagas.demo.model.Candidatura;

import java.time.LocalDateTime;

public record CandidaturaRespostaDTO(
        Long id,
        Long pessoaId,
        Long vagaId,
        LocalDateTime criadaEm
) {
    public static CandidaturaRespostaDTO fromModel(Candidatura candidatura) {
        return new CandidaturaRespostaDTO(
                candidatura.getId(),
                candidatura.getPessoa().getId(),
                candidatura.getVaga().getId(),
                candidatura.getCriadaEm()
        );
    }
}
