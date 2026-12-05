package app;

import config.*;
import domain.*;
import java.util.*;
import repository.*;

/** Teste de integração: exige MySQL, autor Machado de Assis e categoria Literatura. */
public class HibernateLivroDAOTest {

    public static void main(String[] args) {
        HibernateLivroDAO dao = new HibernateLivroDAO();
        String isbnTeste = "9780000000000";
        String tituloOriginal = "Livro Teste Hibernate";
        String tituloAtualizado = "Livro Teste Hibernate Atualizado";

        try {
            if (dao.listarTodos().stream()
                    .anyMatch(l -> l.getIsbn().equals(isbnTeste))) {
                throw new IllegalStateException("O ISBN de teste já existe. Escolha outro ISBN.");
            }

            int id = dao.inserir(new Livro(tituloOriginal, isbnTeste,
                new Autor("Machado de Assis"), new Categoria("Literatura")));
            if (id <= 0) throw new AssertionError("ID de livro não retornado.");

            List<Livro> encontrados = dao.buscarPorTituloOuCategoria("Livro Teste Hibernate");
            Livro carregado = encontrados.stream()
                .filter(l -> l.getIsbn().equals(isbnTeste)).findFirst()
                .orElseThrow(() -> new AssertionError("Livro não encontrado."));

            // As associações são acessadas depois que o DAO já fechou a Session.
            if (!"Machado de Assis".equals(carregado.getAutor().getNome()) ||
                !"Literatura".equals(carregado.getCategoria().getNome())) {
                throw new AssertionError("Associações não foram carregadas corretamente.");
            }

            // Provoca uma violação de ISBN único; a transação deve ser revertida.
            boolean falhaEsperada = false;
            try {
                dao.inserir(new Livro("Tentativa duplicada", isbnTeste,
                    new Autor("Machado de Assis"), new Categoria("Literatura")));
            } catch (RuntimeException esperada) {
                falhaEsperada = true;
            }
            if (!falhaEsperada) throw new AssertionError("A duplicidade deveria falhar.");

            boolean originalPermaneceu = dao.buscarPorTituloOuCategoria(tituloOriginal).stream()
                .anyMatch(l -> l.getIsbn().equals(isbnTeste));
            if (!originalPermaneceu) throw new AssertionError("O registro original foi afetado pela falha.");

            boolean atualizado = dao.atualizar(isbnTeste,
                new Livro(tituloAtualizado, isbnTeste,
                    new Autor("Machado de Assis"), new Categoria("Literatura")));
            if (!atualizado) throw new AssertionError("Atualização não realizada.");

            System.out.println("TESTE APROVADO: CRUD, associações, transação e rollback Hibernate.");
        } finally {
            dao.excluir(isbnTeste);
            HibernateUtil.encerrar();
        }
    }
}
