package lequedevagas.demo.repository;

import lequedevagas.demo.model.Tecnologia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TecnologiaRepository extends JpaRepository<Tecnologia, Long> {
    Optional<Tecnologia> findByNomeIgnoreCase(String nome);
}