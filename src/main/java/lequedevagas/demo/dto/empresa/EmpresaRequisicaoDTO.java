package lequedevagas.demo.dto.empresa;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmpresaRequisicaoDTO(
        @NotBlank(message = "Nome da empresa é obrigatório")
        @Size(max = 120, message = "Nome pode ter no máximo 120 caracteres")
        String nome,

        // Precisa ter ao menos uma letra: um slug só de números se confundiria com o id na URL.
        @NotBlank(message = "Slug identificador é obrigatório")
        @Size(max = 60, message = "Slug pode ter no máximo 60 caracteres")
        @Pattern(regexp = "^(?=.*[a-z])[a-z0-9]+(-[a-z0-9]+)*$",
                message = "Slug deve ter letras minúsculas, números e hífens (ex.: minha-empresa)")
        String slug,

        @NotBlank(message = "Site institucional é obrigatório")
        @Size(max = 200, message = "Site pode ter no máximo 200 caracteres")
        String site,

        @NotBlank(message = "Descrição é obrigatória")
        @Size(max = 1000, message = "Descrição pode ter no máximo 1000 caracteres")
        String descricao
) {}
