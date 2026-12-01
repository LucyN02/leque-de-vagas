package lequedevagas.demo.controller;

import jakarta.validation.Valid;
import lequedevagas.demo.dto.PaginaDTO;
import lequedevagas.demo.dto.vaga.VagaRequisicaoDTO;
import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.service.VagaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/vagas")
public class VagaController {

    private final VagaService vagaService;

    public VagaController(VagaService vagaService) {
        this.vagaService = vagaService;
    }

    // GET /vagas?page=0&size=10&sort=titulo,desc  (size tem teto de 20)
    @GetMapping
    public ResponseEntity<PaginaDTO<VagaRespostaDTO>> listar(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort) {
        return ResponseEntity.ok(vagaService.listar(page, size, sort));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VagaRespostaDTO> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(vagaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<VagaRespostaDTO> criar(@RequestBody @Valid VagaRequisicaoDTO dto) {
        VagaRespostaDTO criada = vagaService.criar(dto);
        return ResponseEntity.created(URI.create("/vagas/" + criada.id())).body(criada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<VagaRespostaDTO> atualizar(@PathVariable Long id,
                                                     @RequestBody @Valid VagaRequisicaoDTO dto) {
        return ResponseEntity.ok(vagaService.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Long id) {
        vagaService.deletar(id);
        return ResponseEntity.noContent().build();
    }
}
