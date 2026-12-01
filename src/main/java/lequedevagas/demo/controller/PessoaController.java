package lequedevagas.demo.controller;

import jakarta.validation.Valid;
import lequedevagas.demo.dto.pessoa.PessoaRequisicaoDTO;
import lequedevagas.demo.dto.pessoa.PessoaRespostaDTO;
import lequedevagas.demo.service.PessoaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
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
        return ResponseEntity.ok(pessoaService.listar());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PessoaRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pessoaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<PessoaRespostaDTO> criar(@RequestBody @Valid PessoaRequisicaoDTO dto) {
        PessoaRespostaDTO criada = pessoaService.criar(dto);
        return ResponseEntity.created(URI.create("/pessoas/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PessoaRespostaDTO> atualizar(@PathVariable Long id,
                                                       @RequestBody @Valid PessoaRequisicaoDTO dto) {
        return ResponseEntity.ok(pessoaService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> apagar(@PathVariable Long id) {
        pessoaService.apagar(id);
        return ResponseEntity.noContent().build();
    }
}
