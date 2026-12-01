package lequedevagas.demo.repository;

import lequedevagas.demo.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {
    Optional<Empresa> findBySlug(String slug);

    List<Empresa> findByNomeContainingIgnoreCaseOrderByNome(String nome);
}