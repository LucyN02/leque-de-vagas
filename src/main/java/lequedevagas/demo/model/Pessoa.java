package lequedevagas.demo.model;

import jakarta.persistence.*;

@Entity
public class Pessoa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String area;

    @Column(nullable = false)
    private String senioridade;

    protected Pessoa() {}

    public Pessoa(String nome, String email, String area, String senioridade) {
        atualizarDados(nome, email, area, senioridade);
    }

    public void atualizarDados(String nome, String email, String area, String senioridade) {
        this.nome = nome;
        this.email = email;
        this.area = area;
        this.senioridade = senioridade;
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getArea() { return area; }
    public String getSenioridade() { return senioridade; }
}
