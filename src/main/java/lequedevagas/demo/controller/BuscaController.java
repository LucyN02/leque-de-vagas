package lequedevagas.demo.controller;

import jakarta.validation.constraints.Size;
import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.service.BuscaService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Sem @Validated na classe: o Spring MVC valida os @Size dos parâmetros sozinho
// (validação de método embutida) e o erro sai como 400 em Problem Details.
@RestController
@RequestMapping("/vagas")
public class BuscaController {
    private final BuscaService buscaService;

    public BuscaController(BuscaService buscaService) {
        this.buscaService = buscaService;
    }

    @GetMapping("/busca")
    public List<VagaRespostaDTO> buscar(
            @RequestParam(required = false)
            @Size(max = 60, message = "a área passa de 60 caracteres")
            String area,
            @RequestParam(required = false)
            @Size(max = 60, message = "a senioridade passa de 60 caracteres")
            String senioridade,
            @RequestParam(required = false)
            Boolean aceitaIniciante,
            @RequestParam(required = false)
            @Size(max = 60, message = "a empresa passa de 60 caracteres")
            String empresa,
            @RequestParam(required = false)
            @Size(max = 40, message = "a tecnologia passa de 40 caracteres")
            String tecnologia) {
        return buscaService.buscar(area, senioridade, aceitaIniciante, empresa, tecnologia);
    }
}
