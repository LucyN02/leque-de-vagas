package lequedevagas.demo.dto.vaga;

import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record VagaRequisicaoDTO(
        @NotBlank(message = "Título é obrigatório") String titulo,
        @NotBlank(message = "Descrição é obrigatória") String descricao,
        @NotBlank(message = "Área é obrigatória") String area,
        @NotBlank(message = "Senioridade é obrigatória") String senioridade,
        @NotBlank(message = "Local é obrigatório") String local,
        @NotNull(message = "Informe se aceita iniciante") Boolean aceitaIniciante,
        @NotNull(message = "Empresa Slug é obrigatório") String empresaSlug,
        @Size(max = 10, message = "no máximo 10 tecnologias por vaga")
        List<@NotBlank(message = "nome de tecnologia em branco") String> tecnologias
) {}






