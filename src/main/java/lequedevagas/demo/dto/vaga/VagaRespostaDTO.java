package lequedevagas.demo.dto.vaga;

import lequedevagas.demo.model.Tecnologia;
import lequedevagas.demo.model.Vaga;
import java.time.LocalDate;
import java.util.List;

public record VagaRespostaDTO(
        Long id,
        String titulo,
        String descricao,
        String area,
        String senioridade,
        String local,
        Boolean aceitaIniciante,
        String empresaSlug,
        List<String> tecnologias,
        LocalDate publicadaEm
) {
    public static VagaRespostaDTO fromModel(Vaga vaga) {
        return new VagaRespostaDTO(
                vaga.getId(),
                vaga.getTitulo(),
                vaga.getDescricao(),
                vaga.getArea(),
                vaga.getSenioridade(),
                vaga.getLocal(),
                vaga.isAceitaIniciante(),
                vaga.getEmpresa().getSlug(),
                vaga.getTecnologias().stream().map(Tecnologia::getNome).sorted().toList(),
                vaga.getPublicadaEm()
        );
    }
}