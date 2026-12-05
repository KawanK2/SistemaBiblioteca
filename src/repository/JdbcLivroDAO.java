package repository;

import java.sql.*;
import config.*;
import domain.*;
import java.util.*;

public class JdbcLivroDAO implements LivroDAO {

    private static final String SELECT_BASE = """
        SELECT l.titulo, l.isbn, a.nome AS nome_autor, c.nome AS nome_categoria
        FROM livros l
        INNER JOIN autores a ON l.id_autor = a.id_autor
        INNER JOIN categorias c ON l.id_categoria = c.id_categoria
        """;

    @Override
    public List<Livro> listarTodos() {
        return executarConsulta(SELECT_BASE + " ORDER BY l.titulo", null);
    }

    @Override
    public List<Livro> buscarPorTituloOuCategoria(String termo) {
        String sql = SELECT_BASE + """
             WHERE l.titulo LIKE ? OR c.nome LIKE ?
             ORDER BY l.titulo
            """;
        return executarConsulta(sql, termo == null ? "" : termo.trim());
    }

    private List<Livro> executarConsulta(String sql, String termo) {
        List<Livro> livros = new ArrayList<>();
        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            if (termo != null) {
                String filtro = "%" + termo + "%";
                comando.setString(1, filtro);
                comando.setString(2, filtro);
            }
            try (ResultSet rs = comando.executeQuery()) {
                while (rs.next()) {
                    livros.add(new Livro(
                        rs.getString("titulo"),
                        rs.getString("isbn"),
                        new Autor(rs.getString("nome_autor")),
                        new Categoria(rs.getString("nome_categoria"))
                    ));
                }
            }
            return livros;
        } catch (SQLException e) {
            throw new ErroRepositorio("Falha ao consultar livros.", e);
        }
    }

    @Override
    public int inserir(Livro livro) {
        String sql = """
            INSERT INTO livros (titulo, isbn, id_autor, id_categoria)
            VALUES (?, ?, ?, ?)
            """;
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, livro.getTitulo());
            ps.setString(2, livro.getIsbn());
            ps.setInt(3, obterId(c, "autores", "id_autor", livro.getAutor().getNome()));
            ps.setInt(4, obterId(c, "categorias", "id_categoria", livro.getCategoria().getNome()));
            if (ps.executeUpdate() != 1) throw new SQLException("Nenhum livro foi inserido.");
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
            throw new SQLException("O banco não retornou o ID do livro.");
        } catch (SQLException e) {
            throw new ErroRepositorio("Falha ao cadastrar livro.", e);
        }
    }

    @Override
    public boolean atualizar(String isbnAtual, Livro livro) {
        String sql = """
            UPDATE livros SET titulo=?, isbn=?, id_autor=?, id_categoria=?
            WHERE isbn=?
            """;
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, livro.getTitulo());
            ps.setString(2, livro.getIsbn());
            ps.setInt(3, obterId(c, "autores", "id_autor", livro.getAutor().getNome()));
            ps.setInt(4, obterId(c, "categorias", "id_categoria", livro.getCategoria().getNome()));
            ps.setString(5, isbnAtual);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new ErroRepositorio("Falha ao atualizar livro.", e);
        }
    }

    @Override
    public boolean excluir(String isbn) {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("DELETE FROM livros WHERE isbn=?")) {
            ps.setString(1, isbn);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new ErroRepositorio("Falha ao excluir livro.", e);
        }
    }

    private int obterId(Connection c, String tabela, String coluna, String nome) throws SQLException {
        String sql = "SELECT " + coluna + " FROM " + tabela + " WHERE nome=?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nome);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        throw new SQLException("Registro não encontrado: " + nome);
    }

    // Operação transacional mantida para a atividade de commit/rollback.
    public int cadastrarCategoriaELivro(Categoria categoria, Livro livro) {
        String sqlCategoria = "INSERT INTO categorias (nome) VALUES (?)";
        String sqlLivro = """
            INSERT INTO livros (titulo, isbn, id_autor, id_categoria)
            VALUES (?, ?, ?, ?)
            """;
        try (Connection c = Conexao.getConexao()) {
            boolean autoCommitOriginal = c.getAutoCommit();
            Throwable falha = null;
            try {
                c.setAutoCommit(false);
                int idCategoria;
                try (PreparedStatement ps = c.prepareStatement(sqlCategoria, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, categoria.getNome());
                    if (ps.executeUpdate() != 1) throw new SQLException("Falha ao inserir categoria.");
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("ID da categoria não retornado.");
                        idCategoria = rs.getInt(1);
                    }
                }
                if (!categoria.getNome().equals(livro.getCategoria().getNome()))
                    throw new SQLException("Categoria do livro incompatível.");
                int idAutor = obterId(c, "autores", "id_autor", livro.getAutor().getNome());
                int idLivro;
                try (PreparedStatement ps = c.prepareStatement(sqlLivro, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, livro.getTitulo());
                    ps.setString(2, livro.getIsbn());
                    ps.setInt(3, idAutor);
                    ps.setInt(4, idCategoria);
                    if (ps.executeUpdate() != 1) throw new SQLException("Falha ao inserir livro.");
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) throw new SQLException("ID do livro não retornado.");
                        idLivro = rs.getInt(1);
                    }
                }
                c.commit();
                return idLivro;
            } catch (SQLException | RuntimeException e) {
                falha = e;
                try { c.rollback(); } catch (SQLException rollback) { e.addSuppressed(rollback); }
                throw new ErroRepositorio("Falha na transação de categoria e livro.", e);
            } finally {
                try { c.setAutoCommit(autoCommitOriginal); }
                catch (SQLException restauracao) {
                    if (falha != null) falha.addSuppressed(restauracao);
                    else throw new ErroRepositorio("Falha ao restaurar auto-commit.", restauracao);
                }
            }
        } catch (SQLException e) {
            throw new ErroRepositorio("Falha ao abrir conexão para transação.", e);
        }
    }
}
