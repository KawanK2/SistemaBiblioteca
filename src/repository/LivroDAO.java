package repository;

import domain.*;
import java.util.*;

public interface LivroDAO {
    List<Livro> listarTodos();
    List<Livro> buscarPorTituloOuCategoria(String termo);
    int inserir(Livro livro);
    boolean atualizar(String isbnAtual, Livro livro);
    boolean excluir(String isbn);
}
