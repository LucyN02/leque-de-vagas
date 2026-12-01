package lequedevagas.demo.dto.pessoa;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PessoaRequisicaoDTO(
    @NotBlank(message = "Nome obrigatório")
    @Size(max = 120, message = "Nome pode ter no máximo 120 caracteres")
    String nome,

    @NotBlank(message = "E-mail é obrigatório")
    @Email(message = "Informe um e-mail válido")
    @Size(max = 160, message = "E-mail pode ter no máximo 160 caracteres")
    String email,

    @NotBlank(message = "Área de interesse é obrigatória")
    @Size(max = 60, message = "Área de interesse pode ter no máximo 60 caracteres")
    String areaInteresse,

    @NotBlank(message = "Senioridade é obrigatória")
    @Size(max = 60, message = "Senioridade pode ter no máximo 60 caracteres")
    String senioridade
) {}
