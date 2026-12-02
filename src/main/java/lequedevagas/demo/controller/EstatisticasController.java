package lequedevagas.demo.controller;

import lequedevagas.demo.service.EstatisticasService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class EstatisticasController {

    private final EstatisticasService estatisticasService;

    public EstatisticasController(EstatisticasService estatisticasService) {
        this.estatisticasService = estatisticasService;
    }

    @GetMapping("/estatisticas")
    public Map<String, Object> resumo() {
        return estatisticasService.resumo();
    }
}