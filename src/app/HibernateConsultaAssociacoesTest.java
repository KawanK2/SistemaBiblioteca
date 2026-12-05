package app;

import config.*;
import domain.*;
import java.util.*;
import repository.*;

/** Demonstra carregamento de Autor e Categoria na mesma consulta dos livros. */
public class HibernateConsultaAssociacoesTest {
    public static void main(String[] args) {
        try {
            List<Livro> livros = new HibernateLivroDAO().listarTodos();
            for (Livro livro : livros) {
                System.out.println(livro.getTitulo() + " | " +
                    livro.getAutor().getNome() + " | " +
                    livro.getCategoria().getNome());
            }
            System.out.println("Consulta concluída. Verifique o SQL JOIN no console.");
        } finally {
            HibernateUtil.encerrar();
        }
    }
}
