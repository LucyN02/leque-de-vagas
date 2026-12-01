package lequedevagas.demo.controller;

import lequedevagas.demo.dto.estatistica.EstatisticasRespostaDTO;
import lequedevagas.demo.service.EstatisticasService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class EstatisticasController {
    private final EstatisticasService estatisticasService;

    public EstatisticasController(EstatisticasService estatisticasService) {
        this.estatisticasService = estatisticasService;
    }

    @GetMapping("/estatisticas")
    public ResponseEntity<EstatisticasRespostaDTO> resumo() {
        return ResponseEntity.ok(estatisticasService.resumo());
    }
}
