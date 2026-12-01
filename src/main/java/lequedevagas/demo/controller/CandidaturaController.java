package lequedevagas.demo.controller;

import jakarta.validation.Valid;
import lequedevagas.demo.dto.candidatura.CandidaturaLoteRequisicaoDTO;
import lequedevagas.demo.dto.candidatura.CandidaturaRequisicaoDTO;
import lequedevagas.demo.dto.candidatura.CandidaturaRespostaDTO;
import lequedevagas.demo.service.CandidaturaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pessoas/{pessoaId}/candidaturas")
public class CandidaturaController {

    private final CandidaturaService candidaturaService;

    public CandidaturaController(CandidaturaService candidaturaService) {
        this.candidaturaService = candidaturaService;
    }

    @GetMapping
    public ResponseEntity<List<CandidaturaRespostaDTO>> listar(@PathVariable Long pessoaId) {
        return ResponseEntity.ok(candidaturaService.listarDaPessoa(pessoaId));
    }

    @PostMapping
    public ResponseEntity<CandidaturaRespostaDTO> criar(@PathVariable Long pessoaId,
                                                        @RequestBody @Valid CandidaturaRequisicaoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidaturaService.candidatar(pessoaId, dto));
    }

    @PostMapping("/lote")
    public ResponseEntity<List<CandidaturaRespostaDTO>> criarEmLote(@PathVariable Long pessoaId,
                                                                    @RequestBody @Valid CandidaturaLoteRequisicaoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidaturaService.candidatarEmLote(pessoaId, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long pessoaId, @PathVariable Long id) {
        candidaturaService.cancelar(pessoaId, id);
        return ResponseEntity.noContent().build();
    }
}
