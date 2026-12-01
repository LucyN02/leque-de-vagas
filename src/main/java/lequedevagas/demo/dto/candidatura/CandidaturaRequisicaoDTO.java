package lequedevagas.demo.dto.candidatura;

import jakarta.validation.constraints.NotNull;

// A pessoa vem da URL (/pessoas/{pessoaId}/candidaturas); no corpo vai só a vaga.
public record CandidaturaRequisicaoDTO(
        @NotNull(message = "vagaId é obrigatório") Long vagaId
) {}
