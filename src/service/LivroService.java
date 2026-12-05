package service;

import domain.*;
import dto.*;
import java.util.*;
import java.util.stream.*;
import repository.*;
import vo.*;

public class LivroService {
    private final LivroDAO livroDAO;

    public LivroService(LivroDAO livroDAO) {
        if (livroDAO == null) throw new IllegalArgumentException("LivroDAO é obrigatório.");
        this.livroDAO = livroDAO;
    }

    public int cadastrar(LivroEntradaDTO dto) {
        return livroDAO.inserir(converterParaDominio(dto));
    }

    public boolean atualizar(String isbnAtual, LivroEntradaDTO dto) {
        if (isbnAtual == null || isbnAtual.isBlank())
            throw new LivroServiceException("O ISBN original é obrigatório para edição.");
        return livroDAO.atualizar(new Isbn(isbnAtual).getValor(), converterParaDominio(dto));
    }

    public boolean excluir(String isbn) {
        return livroDAO.excluir(new Isbn(isbn).getValor());
    }

    public List<LivroSaidaDTO> listarTodos() {
        return livroDAO.listarTodos().stream().map(this::converterParaSaida).collect(Collectors.toList());
    }

    public List<LivroSaidaDTO> pesquisar(String termo) {
        return livroDAO.buscarPorTituloOuCategoria(termo).stream()
            .map(this::converterParaSaida).collect(Collectors.toList());
    }

    private Livro converterParaDominio(LivroEntradaDTO dto) {
        if (dto == null) throw new LivroServiceException("Os dados do livro são obrigatórios.");
        try {
            return new Livro(
                dto.getTitulo(),
                new Isbn(dto.getIsbn()),
                new Autor(dto.getAutor()),
                new Categoria(dto.getCategoria())
            );
        } catch (IllegalArgumentException e) {
            throw new LivroServiceException(e.getMessage(), e);
        }
    }

    private LivroSaidaDTO converterParaSaida(Livro livro) {
        return new LivroSaidaDTO(
            livro.getTitulo(), livro.getAutor().getNome(),
            livro.getIsbn(), livro.getCategoria().getNome()
        );
    }
}
