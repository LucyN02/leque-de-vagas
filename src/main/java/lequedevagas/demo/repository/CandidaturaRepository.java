package lequedevagas.demo.repository;

import lequedevagas.demo.model.Candidatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CandidaturaRepository extends JpaRepository<Candidatura, Long> {

    List<Candidatura> findByPessoaIdOrderById(Long pessoaId);

    Optional<Candidatura> findByIdAndPessoaId(Long id, Long pessoaId);

    boolean existsByPessoaIdAndVagaId(Long pessoaId, Long vagaId);

    // Um delete só, direto no banco, para todas as candidaturas da pessoa.
    // @Modifying avisa que esta consulta muda dados.
    @Modifying
    @Query("delete from Candidatura c where c.pessoa.id = :pessoaId")
    int apagarTodasDaPessoa(@Param("pessoaId") Long pessoaId);

    // Ponte para a frente 4: o BuscaEstatisticasService ainda chama este nome.
    // Quando a frente 4 trocar por count(), este método pode ser apagado.
    default List<Candidatura> listarTodas() {
        return findAll();
    }
}
