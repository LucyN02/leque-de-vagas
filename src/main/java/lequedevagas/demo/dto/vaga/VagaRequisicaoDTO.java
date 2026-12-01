package lequedevagas.demo.dto.vaga;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record VagaRequisicaoDTO(
        @NotBlank(message = "Título é obrigatório")
        @Size(max = 120, message = "Título pode ter no máximo 120 caracteres")
        String titulo,

        @NotBlank(message = "Descrição é obrigatória")
        @Size(max = 1000, message = "Descrição pode ter no máximo 1000 caracteres")
        String descricao,

        @NotBlank(message = "Área é obrigatória")
        @Size(max = 60, message = "Área pode ter no máximo 60 caracteres")
        String area,

        @NotBlank(message = "Senioridade é obrigatória")
        @Size(max = 60, message = "Senioridade pode ter no máximo 60 caracteres")
        String senioridade,

        @NotBlank(message = "Local é obrigatório")
        @Size(max = 120, message = "Local pode ter no máximo 120 caracteres")
        String local,

        @NotNull(message = "Informe se aceita iniciante")
        Boolean aceitaIniciante,

        @NotBlank(message = "Empresa Slug é obrigatório")
        String empresaSlug,

        @Size(max = 10, message = "no máximo 10 tecnologias por vaga")
        List<@NotBlank(message = "nome de tecnologia em branco") String> tecnologias
) {}
