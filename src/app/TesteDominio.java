
package app;

import domain.*;

public class TesteDominio {

    public static void main(String[] args) {

        Autor autor = new Autor("Machado de Assis");

        Categoria categoria = new Categoria("Literatura");

        Livro livro = new Livro(
            "Dom Casmurro",
            "9788535910663",
            autor,
            categoria
        );

        System.out.println("Título: " + livro.getTitulo());
        System.out.println("ISBN: " + livro.getIsbn());
        System.out.println("Autor: " + livro.getAutor().getNome());
        System.out.println("Categoria: " + livro.getCategoria().getNome());
    }
}
