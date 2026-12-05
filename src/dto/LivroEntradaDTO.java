package dto;

public class LivroEntradaDTO {
    private final String titulo;
    private final String autor;
    private final String isbn;
    private final String categoria;

    public LivroEntradaDTO(String titulo, String autor, String isbn, String categoria) {
        this.titulo = titulo;
        this.autor = autor;
        this.isbn = isbn;
        this.categoria = categoria;
    }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public String getIsbn() { return isbn; }
    public String getCategoria() { return categoria; }
}
