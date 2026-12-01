package lequedevagas.demo.model;

import jakarta.persistence.*;
import org.hibernate.annotations.BatchSize;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Vaga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(length = 1000)
    private String descricao;

    @Column(nullable = false)
    private String area;

    @Column(nullable = false)
    private String senioridade;

    private String local;

    private boolean aceitaIniciante;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "empresa_id", nullable = false)
    private Empresa empresa;

    // @BatchSize: na listagem paginada, as tecnologias de todas as vagas da página
    // são carregadas num único select extra (evita N+1 sem paginar em memória).
    @ManyToMany
    @BatchSize(size = 20)
    @JoinTable(
            name = "vaga_tecnologia",
            joinColumns = @JoinColumn(name = "vaga_id"),
            inverseJoinColumns = @JoinColumn(name = "tecnologia_id")
    )
    private Set<Tecnologia> tecnologias = new HashSet<>();

    private LocalDate publicadaEm;

    protected Vaga() {}

    public Vaga(String titulo, String descricao, String area, String senioridade,
                String local, boolean aceitaIniciante, Empresa empresa) {
        atualizarDados(
                titulo, descricao, area, senioridade, local, aceitaIniciante, empresa);
        this.publicadaEm = LocalDate.now();
    }

    public void atualizarDados(String titulo, String descricao, String area, String senioridade,
                               String local, boolean aceitaIniciante, Empresa empresa) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.area = area;
        this.senioridade = senioridade;
        this.local = local;
        this.aceitaIniciante = aceitaIniciante;
        this.empresa = empresa;
    }

    public void atualizarTecnologias(Set<Tecnologia> novas) {
        tecnologias.clear();
        tecnologias.addAll(novas);
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public String getDescricao() { return descricao; }
    public String getArea() { return area; }
    public String getSenioridade() { return senioridade; }
    public String getLocal() { return local; }
    public boolean isAceitaIniciante() { return aceitaIniciante; }
    public Empresa getEmpresa() { return empresa; }
    public Set<Tecnologia> getTecnologias() { return Set.copyOf(tecnologias); }
    public LocalDate getPublicadaEm() { return publicadaEm; }
}