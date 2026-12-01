package lequedevagas.demo.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

// Uma pessoa só pode se candidatar uma vez a cada vaga:
// o banco garante isso com a restrição única (pessoa_id, vaga_id).
@Entity
@Table(
        name = "candidatura",
        uniqueConstraints = @UniqueConstraint(columnNames = {"pessoa_id", "vaga_id"})
)
public class Candidatura {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pessoa_id", nullable = false)
    private Pessoa pessoa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vaga_id", nullable = false)
    private Vaga vaga;

    @Column(nullable = false)
    private LocalDateTime criadaEm;

    protected Candidatura() {}

    public Candidatura(Pessoa pessoa, Vaga vaga) {
        this.pessoa = pessoa;
        this.vaga = vaga;
        this.criadaEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Pessoa getPessoa() { return pessoa; }
    public Vaga getVaga() { return vaga; }
    public LocalDateTime getCriadaEm() { return criadaEm; }
}
