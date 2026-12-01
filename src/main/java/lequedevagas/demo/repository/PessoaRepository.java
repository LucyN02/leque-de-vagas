package lequedevagas.demo.repository;

import lequedevagas.demo.model.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PessoaRepository extends JpaRepository<Pessoa, Long> {

    boolean existsByEmailIgnoreCase(String email);

    // Usado no PUT: o e-mail pode ser o da própria pessoa, mas não o de outra.
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
}
