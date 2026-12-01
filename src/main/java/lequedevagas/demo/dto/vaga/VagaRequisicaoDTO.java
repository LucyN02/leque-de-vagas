package lequedevagas.demo.dto.vaga;

import jakarta.validation.constraints.NotBlank;

public record VagaRequisicaoDTO(
        @NotBlank(message = "Título é obrigatório") String titulo,
        String descricao,
        @NotBlank(message = "Área é obrigatória") String area,
        @NotBlank(message = "Senioridade é obrigatória") String senioridade,
        String local,
        Boolean aceitaIniciante,
        @NotBlank(message = "Slug da empresa é obrigatório") String empresaSlug
) {}
