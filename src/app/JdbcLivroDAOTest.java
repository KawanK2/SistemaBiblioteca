package app;

import domain.*;
import java.util.*;
import repository.*;

public class JdbcLivroDAOTest {
    private static String isbnTeste() {
        String base = "978000000000";
        int soma = 0;
        for (int i = 0; i < 12; i++)
            soma += Character.getNumericValue(base.charAt(i)) * (i % 2 == 0 ? 1 : 3);
        return base + ((10 - soma % 10) % 10);
    }

    public static void main(String[] args) {
        JdbcLivroDAO dao = new JdbcLivroDAO();
        String isbn = isbnTeste();
        Livro livro = new Livro("Teste DAO JDBC", isbn,
            new Autor("Machado de Assis"), new Categoria("Literatura"));
        try {
            dao.inserir(livro);
            List<Livro> encontrados = dao.buscarPorTituloOuCategoria("Teste DAO JDBC");
            if (encontrados.stream().noneMatch(l -> l.getIsbn().equals(isbn)))
                throw new AssertionError("Livro não apareceu na pesquisa JDBC.");
            Livro alterado = new Livro("Teste DAO JDBC Atualizado", isbn,
                new Autor("Machado de Assis"), new Categoria("Literatura"));
            if (!dao.atualizar(isbn, alterado))
                throw new AssertionError("Atualização JDBC falhou.");
            if (!dao.excluir(isbn))
                throw new AssertionError("Exclusão JDBC falhou.");
            System.out.println("TESTE APROVADO: contrato CRUD da implementação JDBC.");
        } finally {
            dao.excluir(isbn);
        }
    }
}
