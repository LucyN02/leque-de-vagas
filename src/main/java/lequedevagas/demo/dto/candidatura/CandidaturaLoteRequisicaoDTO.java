package lequedevagas.demo.dto.candidatura;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record CandidaturaLoteRequisicaoDTO(
        @NotEmpty(message = "vagaIds é obrigatório e não pode ser vazio")
        List<@NotNull(message = "vagaIds não pode ter valor nulo") Long> vagaIds
) {}
