package domain;

import jakarta.persistence.*;

@Entity
@Table(name = "autores")
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_autor")
    private Integer idAutor;

    @Column(name = "nome", nullable = false, length = 150)
    private String nome;

    protected Autor() {
        // Construtor exigido pelo Hibernate.
    }

    public Autor(String nome) {
        setNome(nome);
    }

    public Integer getIdAutor() { return idAutor; }
    public String getNome() { return nome; }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do autor é obrigatório.");
        }
        this.nome = nome.trim();
    }
}
