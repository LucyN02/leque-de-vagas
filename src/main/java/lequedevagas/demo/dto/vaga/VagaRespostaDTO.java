package lequedevagas.demo.dto.vaga;

import lequedevagas.demo.model.Vaga;

public record VagaRespostaDTO(
        Long id,
        String titulo,
        String descricao,
        String area,
        String senioridade,
        String local,
        boolean aceitaIniciante,
        String empresaSlug
) {

    public static VagaRespostaDTO fromModel(Vaga vaga) {
        return new VagaRespostaDTO(
                vaga.id(),
                vaga.titulo(),
                vaga.descricao(),
                vaga.area(),
                vaga.senioridade(),
                vaga.local(),
                vaga.aceitaIniciante(),
                vaga.empresaSlug()
        );
    }
}
