package lequedevagas.demo.repository;

import lequedevagas.demo.model.Vaga;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findAll();

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Optional<Vaga> findById(Long id);

    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findByEmpresaSlugOrderById(String slug);

    long countByEmpresaSlug(String slug);
}