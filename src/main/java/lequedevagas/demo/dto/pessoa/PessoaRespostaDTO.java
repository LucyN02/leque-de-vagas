package lequedevagas.demo.dto.pessoa;

import lequedevagas.demo.model.Pessoa;

public record PessoaRespostaDTO(
    Long id,
    String nome,
    String email,
    String areaInteresse,
    String senioridade
) {
    public static PessoaRespostaDTO fromModel(Pessoa pessoa) {
        return new PessoaRespostaDTO(
            pessoa.id(),
            pessoa.nome(),
            pessoa.email(),
            pessoa.area(),
            pessoa.senioridade()
        );
    }
}
