package repository;

import config.*;
import domain.*;
import java.util.*;
import java.util.function.*;
import org.hibernate.*;
import vo.*;

/** Implementação Hibernate do mesmo contrato usado pela versão JDBC. */
public class HibernateLivroDAO implements LivroDAO {

    private static final String CONSULTA_COM_ASSOCIACOES =
        "select l from Livro l join fetch l.autor join fetch l.categoria ";

    @Override
    public List<Livro> listarTodos() {
        try (Session sessao = HibernateUtil.getSessionFactory().openSession()) {
            return sessao.createQuery(
                CONSULTA_COM_ASSOCIACOES + "order by l.titulo", Livro.class
            ).getResultList();
        } catch (RuntimeException e) {
            throw new ErroRepositorio("Falha ao listar livros com Hibernate.", e);
        }
    }

    @Override
    public List<Livro> buscarPorTituloOuCategoria(String termo) {
        String filtro = "%" + (termo == null ? "" : termo.trim()) + "%";
        try (Session sessao = HibernateUtil.getSessionFactory().openSession()) {
            return sessao.createQuery(
                CONSULTA_COM_ASSOCIACOES +
                "where lower(l.titulo) like lower(:filtro) " +
                "or lower(l.categoria.nome) like lower(:filtro) order by l.titulo",
                Livro.class
            ).setParameter("filtro", filtro).getResultList();
        } catch (RuntimeException e) {
            throw new ErroRepositorio("Falha ao pesquisar livros com Hibernate.", e);
        }
    }

    @Override
    public int inserir(Livro livro) {
        return executarTransacao(sessao -> {
            Autor autor = obterAutor(sessao, livro.getAutor().getNome());
            Categoria categoria = obterCategoria(sessao, livro.getCategoria().getNome());
            Livro persistido = new Livro(
                livro.getTitulo(), livro.getIsbnVO(), autor, categoria
            );
            sessao.persist(persistido);
            sessao.flush();
            return persistido.getIdLivro();
        });
    }

    @Override
    public boolean atualizar(String isbnAtual, Livro dados) {
        return executarTransacao(sessao -> {
            Livro existente = sessao.createQuery(
                CONSULTA_COM_ASSOCIACOES + "where l.isbn.valor = :isbn", Livro.class
            ).setParameter("isbn", new Isbn(isbnAtual).getValor())
             .uniqueResult();

            if (existente == null) return false;

            Autor autor = obterAutor(sessao, dados.getAutor().getNome());
            Categoria categoria = obterCategoria(sessao, dados.getCategoria().getNome());
            existente.atualizarDados(dados.getTitulo(), dados.getIsbnVO(), autor, categoria);
            return true;
        });
    }

    @Override
    public boolean excluir(String isbn) {
        return executarTransacao(sessao -> {
            Livro existente = sessao.createQuery(
                "select l from Livro l where l.isbn.valor = :isbn", Livro.class
            ).setParameter("isbn", new Isbn(isbn).getValor())
             .uniqueResult();
            if (existente == null) return false;
            sessao.remove(existente);
            return true;
        });
    }

    private Autor obterAutor(Session sessao, String nome) {
        Autor autor = sessao.createQuery(
            "from Autor a where a.nome = :nome", Autor.class
        ).setParameter("nome", nome).uniqueResult();
        if (autor == null) throw new ErroRepositorio("Autor não encontrado: " + nome);
        return autor;
    }

    private Categoria obterCategoria(Session sessao, String nome) {
        Categoria categoria = sessao.createQuery(
            "from Categoria c where c.nome = :nome", Categoria.class
        ).setParameter("nome", nome).uniqueResult();
        if (categoria == null) throw new ErroRepositorio("Categoria não encontrada: " + nome);
        return categoria;
    }

    private <T> T executarTransacao(Function<Session, T> operacao) {
        try (Session sessao = HibernateUtil.getSessionFactory().openSession()) {
            Transaction transacao = sessao.beginTransaction();
            try {
                T resultado = operacao.apply(sessao);
                transacao.commit();
                return resultado;
            } catch (RuntimeException e) {
                if (transacao.isActive()) {
                    try {
                        transacao.rollback();
                    } catch (RuntimeException falhaRollback) {
                        e.addSuppressed(falhaRollback);
                    }
                }
                throw e;
            }
        } catch (RuntimeException e) {
            if (e instanceof ErroRepositorio) throw e;
            throw new ErroRepositorio("Falha na operação Hibernate; transação revertida.", e);
        }
    }
}
