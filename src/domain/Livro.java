package domain;

import jakarta.persistence.*;
import vo.*;

@Entity
@Table(name = "livros")
public class Livro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_livro")
    private Integer idLivro;

    @Column(name = "titulo", nullable = false, length = 200)
    private String titulo;

    @Embedded
    @AttributeOverride(name = "valor", column = @Column(name = "isbn", nullable = false, unique = true, length = 20))
    private Isbn isbn;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_autor", nullable = false,
        foreignKey = @ForeignKey(name = "fk_livro_autor"))
    private Autor autor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_categoria", nullable = false,
        foreignKey = @ForeignKey(name = "fk_livro_categoria"))
    private Categoria categoria;

    protected Livro() {
        // Construtor exigido pelo Hibernate.
    }

    public Livro(String titulo, String isbn, Autor autor, Categoria categoria) {
        this(titulo, new Isbn(isbn), autor, categoria);
    }

    public Livro(String titulo, Isbn isbn, Autor autor, Categoria categoria) {
        validarDados(titulo, isbn, autor, categoria);
        this.titulo = titulo.trim();
        this.isbn = isbn;
        this.autor = autor;
        this.categoria = categoria;
    }

    private void validarDados(String titulo, Isbn isbn, Autor autor, Categoria categoria) {
        if (titulo == null || titulo.trim().isEmpty())
            throw new IllegalArgumentException("O título é obrigatório.");
        if (isbn == null) throw new IllegalArgumentException("O ISBN é obrigatório.");
        if (autor == null) throw new IllegalArgumentException("O autor é obrigatório.");
        if (categoria == null) throw new IllegalArgumentException("A categoria é obrigatória.");
    }

    public void atualizarDados(String titulo, Isbn isbn, Autor autor, Categoria categoria) {
        validarDados(titulo, isbn, autor, categoria);
        this.titulo = titulo.trim();
        this.isbn = isbn;
        this.autor = autor;
        this.categoria = categoria;
    }

    public Integer getIdLivro() { return idLivro; }
    public String getTitulo() { return titulo; }
    public String getIsbn() { return isbn.getValor(); }
    public Isbn getIsbnVO() { return isbn; }
    public Autor getAutor() { return autor; }
    public Categoria getCategoria() { return categoria; }
}
