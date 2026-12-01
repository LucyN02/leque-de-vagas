package lequedevagas.demo.dto.pessoa;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PessoaRequisicaoDTO(
        @NotBlank(message = "Nome é obrigatório")
        @Size(max = 255, message = "Nome deve ter no máximo 255 caracteres")
        String nome,

        @NotBlank(message = "E-mail é obrigatório")
        @Email(message = "Informe um e-mail válido")
        @Size(max = 255, message = "E-mail deve ter no máximo 255 caracteres")
        String email,

        @NotBlank(message = "Área é obrigatória")
        @Size(max = 255, message = "Área deve ter no máximo 255 caracteres")
        String area,

        @NotBlank(message = "Senioridade é obrigatória")
        @Size(max = 255, message = "Senioridade deve ter no máximo 255 caracteres")
        String senioridade
) {}
