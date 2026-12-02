package lequedevagas.demo.repository;

import lequedevagas.demo.dto.estatistica.ContagemDTO;
import lequedevagas.demo.model.Vaga;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface VagaRepository extends JpaRepository<Vaga, Long> {

    @Query("""
        select v from Vaga v
        where (:area is null or v.area = :area)
          and (:senioridade is null or v.senioridade = :senioridade)
          and (:aceitaIniciante is null or v.aceitaIniciante = :aceitaIniciante)
          and (:empresa is null or cast(v.empresaId as String) = :empresa)
        order by v.id
        """)
    List<Vaga> buscar(
            @Param("area") String area,
            @Param("senioridade") String senioridade,
            @Param("aceitaIniciante") Boolean aceitaIniciante,
            @Param("empresa") String empresa,
            @Param("tecnologia") String tecnologia
    );

    long countByAceitaInicianteTrue();

    @Query("""
            select new lequedevagas.demo.dto.estatistica.ContagemDTO(v.area, count(v))
            from Vaga v
            group by v.area
            order by v.area
            """)
    List<ContagemDTO> contarPorArea();

    @Query("""
            select new lequedevagas.demo.dto.estatistica.ContagemDTO(v.senioridade, count(v))
            from Vaga v
            group by v.senioridade
            order by v.senioridade
            """)
    List<ContagemDTO> contarPorSenioridade();

    @Query("""
            select new lequedevagas.demo.dto.estatistica.ContagemDTO(
                cast(v.empresaId as String), count(v)
            )
            from Vaga v
            group by v.empresaId
            order by v.empresaId
            """)
    List<ContagemDTO> contarPorEmpresa();
}