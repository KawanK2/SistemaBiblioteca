package domain;

import jakarta.persistence.*;

@Entity
@Table(name = "categorias")
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_categoria")
    private Integer idCategoria;

    @Column(name = "nome", nullable = false, length = 100, unique = true)
    private String nome;

    protected Categoria() {
        // Construtor exigido pelo Hibernate.
    }

    public Categoria(String nome) {
        setNome(nome);
    }

    public Integer getIdCategoria() { return idCategoria; }
    public String getNome() { return nome; }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome da categoria é obrigatório.");
        }
        this.nome = nome.trim();
    }
}
