package repository;

import domain.*;
import java.util.*;

public class MemoriaLivroDAO implements LivroDAO {
    private final List<Livro> livros = new ArrayList<>();
    private int proximoId = 1;

    @Override public List<Livro> listarTodos() { return new ArrayList<>(livros); }

    @Override public List<Livro> buscarPorTituloOuCategoria(String termo) {
        String filtro = termo == null ? "" : termo.toLowerCase();
        return livros.stream().filter(l ->
            l.getTitulo().toLowerCase().contains(filtro) ||
            l.getCategoria().getNome().toLowerCase().contains(filtro)
        ).toList();
    }

    @Override public int inserir(Livro livro) {
        if (livros.stream().anyMatch(l -> l.getIsbn().equals(livro.getIsbn())))
            throw new ErroRepositorio("Já existe um livro com esse ISBN.");
        livros.add(livro);
        return proximoId++;
    }

    @Override public boolean atualizar(String isbnAtual, Livro livro) {
        for (int i = 0; i < livros.size(); i++) {
            if (livros.get(i).getIsbn().equals(isbnAtual)) {
                if (!isbnAtual.equals(livro.getIsbn()) &&
                    livros.stream().anyMatch(l -> l.getIsbn().equals(livro.getIsbn())))
                    throw new ErroRepositorio("Já existe um livro com esse ISBN.");
                livros.set(i, livro);
                return true;
            }
        }
        return false;
    }

    @Override public boolean excluir(String isbn) {
        return livros.removeIf(l -> l.getIsbn().equals(isbn));
    }
}
