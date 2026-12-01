package lequedevagas.demo.dto.candidatura;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record LoteDeCandidaturasDTO(
        @NotEmpty(message = "informe ao menos uma vaga")
        @Size(max = 10, message = "no máximo 10 vagas por vez")
        List<@NotNull(message = "vaga nula na lista") Long> vagaIds
) { }
