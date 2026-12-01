package lequedevagas.demo.controller;

import jakarta.validation.Valid;
import lequedevagas.demo.dto.pessoa.PessoaRequisicaoDTO;
import lequedevagas.demo.dto.pessoa.PessoaRespostaDTO;
import lequedevagas.demo.service.PessoaService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pessoas")
public class PessoaController {

    private final PessoaService pessoaService;

    public PessoaController(PessoaService pessoaService) {
        this.pessoaService = pessoaService;
    }

    @GetMapping
    public ResponseEntity<List<PessoaRespostaDTO>> listar() {
        return ResponseEntity.ok(pessoaService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PessoaRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pessoaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<PessoaRespostaDTO> criar(@RequestBody @Valid PessoaRequisicaoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pessoaService.criar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PessoaRespostaDTO> atualizar(@PathVariable Long id,
                                                       @RequestBody @Valid PessoaRequisicaoDTO dto) {
        return ResponseEntity.ok(pessoaService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        pessoaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
