package lequedevagas.demo.dto.candidatura;

import lequedevagas.demo.model.Candidatura;
import java.time.LocalDateTime;

public record CandidaturaRespostaDTO(
    Long id,
    Long vagaId,
    String vagaTitulo,
    String empresaSlug,
    LocalDateTime criadaEm
) {
    public static CandidaturaRespostaDTO fromModel(Candidatura candidatura) {
        return new CandidaturaRespostaDTO(
            candidatura.id(),
            candidatura.vaga().getId(),
            candidatura.vaga().getTitulo(),
            candidatura.vaga().getEmpresa().getSlug(),
            candidatura.criadaEm()
        );
    }
}
