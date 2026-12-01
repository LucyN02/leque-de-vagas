package lequedevagas.demo.repository;

import lequedevagas.demo.dto.estatistica.ContagemDTO;
import lequedevagas.demo.model.Vaga;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findAll();

    // Paginado: só a empresa vem no join (ManyToOne). As tecnologias vêm por
    // @BatchSize, para o limit/offset ser aplicado no banco, e não em memória.
    @Override
    @EntityGraph(attributePaths = {"empresa"})
    Page<Vaga> findAll(Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    Optional<Vaga> findById(Long id);

    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    List<Vaga> findByEmpresaSlugOrderById(String slug);

    long countByEmpresaSlug(String slug);

    @EntityGraph(attributePaths = {"empresa", "tecnologias"})
    @Query("""
            select v from Vaga v
            where (:area is null or lower(v.area) = lower(cast(:area as String)))
              and (:senioridade is null or lower(v.senioridade) = lower(cast(:senioridade as String)))
              and (:aceitaIniciante is null or v.aceitaIniciante = :aceitaIniciante)
              and (:empresa is null or v.empresa.slug = cast(:empresa as String))
              and (:tecnologia is null or exists (
                    select t from v.tecnologias t
                    where lower(t.nome) = lower(cast(:tecnologia as String))))
            order by v.id
            """)
    List<Vaga> buscar(@Param("area") String area,
                      @Param("senioridade") String senioridade,
                      @Param("aceitaIniciante") Boolean aceitaIniciante,
                      @Param("empresa") String empresa,
                      @Param("tecnologia") String tecnologia);

    @Query("""
            select new lequedevagas.demo.dto.estatistica.ContagemDTO(v.area, count(v))
            from Vaga v
            group by v.area
            order by v.area
            """)
    List<ContagemDTO> contarPorArea();

    long countByAceitaInicianteTrue();

    @Query("""
            select new lequedevagas.demo.dto.estatistica.ContagemDTO(v.senioridade, count(v))
            from Vaga v
            group by v.senioridade
            order by v.senioridade
            """)
    List<ContagemDTO> contarPorSenioridade();

    @Query("""
            select new lequedevagas.demo.dto.estatistica.ContagemDTO(v.empresa.slug, count(v))
            from Vaga v
            group by v.empresa.slug
            order by v.empresa.slug
            """)
    List<ContagemDTO> contarPorEmpresa();
}