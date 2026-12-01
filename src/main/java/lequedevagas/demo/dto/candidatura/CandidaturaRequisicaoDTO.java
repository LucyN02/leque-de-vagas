package lequedevagas.demo.dto.candidatura;

import jakarta.validation.constraints.NotNull;

public record CandidaturaRequisicaoDTO(
    @NotNull(message = "a vaga é obrigatória") Long vagaId
) {}