package lequedevagas.demo.repository;

import lequedevagas.demo.model.Candidatura;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    @EntityGraph(attributePaths = {"vaga", "vaga.empresa"})
    List<Candidatura> findByPessoaIdOrderByCriadaEm(Long pessoaId);

    Optional<Candidatura> findByIdAndPessoaId(Long id, Long pessoaId);

    boolean existsByPessoaIdAndVagaId(Long pessoaId, Long vagaId);

    @Modifying
    @Query("delete from Candidatura c where c.pessoa.id = :pessoaId")
    int apagarTodasCandidaturasDaPessoa(@Param("pessoaId") Long pessoaId);

    @Modifying
    @Query("delete from Candidatura c where c.vaga.id = :vagaId")
    int apagarTodasCandidaturasDaVaga(@Param("vagaId") Long vagaId);
}
