package lequedevagas.demo.controller;

import jakarta.validation.Valid;
import lequedevagas.demo.dto.candidatura.CandidaturaRequisicaoDTO;
import lequedevagas.demo.dto.candidatura.CandidaturaRespostaDTO;
import lequedevagas.demo.dto.candidatura.LoteDeCandidaturasDTO;
import lequedevagas.demo.service.CandidaturaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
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
        return ResponseEntity.ok(candidaturaService.listarDa(pessoaId));
    }

    @PostMapping
    public ResponseEntity<CandidaturaRespostaDTO> candidatar(@PathVariable Long pessoaId,
                                                             @Valid @RequestBody CandidaturaRequisicaoDTO entrada) {
        CandidaturaRespostaDTO criada = candidaturaService.candidatar(pessoaId, entrada);
        return ResponseEntity
                .created(URI.create("/pessoas/" + pessoaId + "/candidaturas/" + criada.id()))
                .body(criada);
    }

    @PostMapping("/lote")
    public ResponseEntity<List<CandidaturaRespostaDTO>> candidatarEmLote(@PathVariable Long pessoaId,
                                                                         @Valid @RequestBody LoteDeCandidaturasDTO lote) {
        return ResponseEntity.status(HttpStatus.CREATED).body(candidaturaService.candidatarEmLote(pessoaId, lote));
    }

    @DeleteMapping("/{candidaturaId}")
    public ResponseEntity<Void> desistir(@PathVariable Long pessoaId, @PathVariable Long candidaturaId) {
        candidaturaService.desistir(pessoaId, candidaturaId);
        return ResponseEntity.noContent().build();
    }
}
