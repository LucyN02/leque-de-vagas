package lequedevagas.demo.controller;

import jakarta.validation.Valid;
import lequedevagas.demo.dto.empresa.EmpresaRequisicaoDTO;
import lequedevagas.demo.dto.empresa.EmpresaRespostaDTO;
import lequedevagas.demo.dto.vaga.VagaRespostaDTO;
import lequedevagas.demo.service.EmpresaService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/empresas")
public class EmpresaController {

    private final EmpresaService empresaService;

    public EmpresaController(EmpresaService empresaService) {
        this.empresaService = empresaService;
    }

    // GET /empresas  ou  GET /empresas?nome=tech
    @GetMapping
    public ResponseEntity<List<EmpresaRespostaDTO>> listar(@RequestParam(required = false) String nome) {
        return ResponseEntity.ok(empresaService.listar(nome));
    }

    // {idOuSlug}: aceita /empresas/1 ou /empresas/aurora-tech
    @GetMapping("/{idOuSlug}")
    public ResponseEntity<EmpresaRespostaDTO> buscar(@PathVariable String idOuSlug) {
        return ResponseEntity.ok(empresaService.buscar(idOuSlug));
    }

    @PostMapping
    public ResponseEntity<EmpresaRespostaDTO> criar(@RequestBody @Valid EmpresaRequisicaoDTO dto) {
        EmpresaRespostaDTO criada = empresaService.criar(dto);
        return ResponseEntity.created(URI.create("/empresas/" + criada.slug())).body(criada);
    }

    @PutMapping("/{idOuSlug}")
    public ResponseEntity<EmpresaRespostaDTO> atualizar(@PathVariable String idOuSlug,
                                                        @RequestBody @Valid EmpresaRequisicaoDTO dto) {
        return ResponseEntity.ok(empresaService.atualizar(idOuSlug, dto));
    }

    @DeleteMapping("/{idOuSlug}")
    public ResponseEntity<Void> apagar(@PathVariable String idOuSlug) {
        empresaService.apagar(idOuSlug);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{idOuSlug}/vagas")
    public ResponseEntity<List<VagaRespostaDTO>> listarVagas(@PathVariable String idOuSlug) {
        return ResponseEntity.ok(empresaService.vagasDaEmpresa(idOuSlug));
    }
}
