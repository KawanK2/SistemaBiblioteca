
package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import config.Conexao;
import domain.Autor;
import domain.Categoria;
import domain.Livro;

public class LivroRepository {

    private List<Livro> livros = new ArrayList<>();

    // Salva um livro no repositório
    public void salvar(Livro livro) {

        if (livro == null) {
            throw new IllegalArgumentException(
                "O livro não pode ser nulo."
            );
        }

        if (buscarPorIsbn(livro.getIsbn()) != null) {
            throw new IllegalArgumentException(
                "Já existe um livro cadastrado com este ISBN."
            );
        }

        livros.add(livro);
    }

    // Busca um livro pelo ISBN
    public Livro buscarPorIsbn(String isbn) {

        for (Livro livro : livros) {

            if (livro.getIsbn().equalsIgnoreCase(isbn)) {
                return livro;
            }
        }

        return null;
    }

    // Retorna todos os livros cadastrados
    public List<Livro> listarTodos() {
        return new ArrayList<>(livros);
    }

    // Retorna a quantidade de livros
    public int quantidadeLivros() {
        return livros.size();
    }
    
    public List<Livro> buscarPorTituloOuCategoria(String pesquisa)
            throws SQLException {

        List<Livro> livros = new ArrayList<>();

        String sql = """
            SELECT
                l.titulo,
                l.isbn,
                a.nome AS nome_autor,
                c.nome AS nome_categoria
            FROM livros l
            INNER JOIN autores a
                ON l.id_autor = a.id_autor
            INNER JOIN categorias c
                ON l.id_categoria = c.id_categoria
            WHERE l.titulo LIKE ?
               OR c.nome LIKE ?
            ORDER BY l.titulo
            """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            String termo = "%" + pesquisa.trim() + "%";

            comando.setString(1, termo);
            comando.setString(2, termo);

            try (ResultSet resultado = comando.executeQuery()) {

                while (resultado.next()) {

                    Autor autor = new Autor(
                        resultado.getString("nome_autor")
                    );

                    Categoria categoria = new Categoria(
                        resultado.getString("nome_categoria")
                    );

                    Livro livro = new Livro(
                        resultado.getString("titulo"),
                        resultado.getString("isbn"),
                        autor,
                        categoria
                    );

                    livros.add(livro);
                }
            }
        }

        return livros;
    }
    public int inserir(Livro livro) throws SQLException {

        String sql = """
            INSERT INTO livros
                (titulo, isbn, id_autor, id_categoria)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            int idAutor = obterIdAutor(conexao, livro.getAutor().getNome());
            int idCategoria = obterIdCategoria(
                conexao, livro.getCategoria().getNome()
            );

            comando.setString(1, livro.getTitulo());
            comando.setString(2, livro.getIsbn());
            comando.setInt(3, idAutor);
            comando.setInt(4, idCategoria);

            int linhasAfetadas = comando.executeUpdate();

            if (linhasAfetadas != 1) {
                throw new SQLException("A inserção não foi concluída.");
            }

            try (ResultSet chaves = comando.getGeneratedKeys()) {

                if (chaves.next()) {
                    return chaves.getInt(1);
                }
            }

            throw new SQLException("Não foi possível recuperar o ID gerado.");
        }
    }
    private int obterIdAutor(Connection conexao, String nome)
            throws SQLException {

        String sql = "SELECT id_autor FROM autores WHERE nome = ?";

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("id_autor");
                }
            }
        }

        throw new SQLException("Autor não encontrado.");
    }

    private int obterIdCategoria(Connection conexao, String nome)
            throws SQLException {

        String sql = "SELECT id_categoria FROM categorias WHERE nome = ?";

        try (PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, nome);

            try (ResultSet resultado = comando.executeQuery()) {

                if (resultado.next()) {
                    return resultado.getInt("id_categoria");
                }
            }
        }

        throw new SQLException("Categoria não encontrada.");
    }
    public boolean atualizar(String isbnAtual, Livro livro)
            throws SQLException {

        String sql = """
            UPDATE livros
            SET titulo = ?,
                isbn = ?,
                id_autor = ?,
                id_categoria = ?
            WHERE isbn = ?
            """;

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            int idAutor = obterIdAutor(conexao, livro.getAutor().getNome());
            int idCategoria = obterIdCategoria(
                conexao, livro.getCategoria().getNome()
            );

            comando.setString(1, livro.getTitulo());
            comando.setString(2, livro.getIsbn());
            comando.setInt(3, idAutor);
            comando.setInt(4, idCategoria);
            comando.setString(5, isbnAtual);

            int linhasAfetadas = comando.executeUpdate();

            return linhasAfetadas == 1;
        }
    }
    public boolean excluir(String isbn) throws SQLException {

        String sql = "DELETE FROM livros WHERE isbn = ?";

        try (Connection conexao = Conexao.getConexao();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, isbn);

            int linhasAfetadas = comando.executeUpdate();

            return linhasAfetadas == 1;
        }
    }
    public int cadastrarCategoriaELivro(
            Categoria categoria, Livro livro) throws SQLException {

        String sqlCategoria = """
            INSERT INTO categorias (nome)
            VALUES (?)
            """;

        String sqlLivro = """
            INSERT INTO livros
                (titulo, isbn, id_autor, id_categoria)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conexao = Conexao.getConexao()) {

            boolean autoCommitOriginal = conexao.getAutoCommit();
            Throwable falha = null;

            try {

                // Inicia a transação
                conexao.setAutoCommit(false);

                // 1. Insere a categoria
                int idCategoria;

                try (PreparedStatement comandoCategoria =
                        conexao.prepareStatement(
                            sqlCategoria, Statement.RETURN_GENERATED_KEYS)) {

                    comandoCategoria.setString(1, categoria.getNome());

                    int linhas = comandoCategoria.executeUpdate();

                    if (linhas != 1) {
                        throw new SQLException(
                            "Não foi possível inserir a categoria."
                        );
                    }

                    try (ResultSet chaves = comandoCategoria.getGeneratedKeys()) {

                        if (!chaves.next()) {
                            throw new SQLException(
                                "Não foi possível recuperar o ID da categoria."
                            );
                        }

                        idCategoria = chaves.getInt(1);
                    }
                }

                // 2. Obtém o ID do autor já cadastrado
                int idAutor = obterIdAutor(
                    conexao, livro.getAutor().getNome()
                );

                // Confere se o livro pertence à categoria informada
                if (!livro.getCategoria().getNome()
                        .equals(categoria.getNome())) {

                    throw new SQLException(
                        "A categoria do livro não corresponde à categoria informada."
                    );
                }

                // 3. Insere o livro
                int idLivro;

                try (PreparedStatement comandoLivro =
                        conexao.prepareStatement(
                            sqlLivro, Statement.RETURN_GENERATED_KEYS)) {

                    comandoLivro.setString(1, livro.getTitulo());
                    comandoLivro.setString(2, livro.getIsbn());
                    comandoLivro.setInt(3, idAutor);
                    comandoLivro.setInt(4, idCategoria);

                    int linhas = comandoLivro.executeUpdate();

                    if (linhas != 1) {
                        throw new SQLException(
                            "Não foi possível inserir o livro."
                        );
                    }

                    try (ResultSet chaves = comandoLivro.getGeneratedKeys()) {

                        if (!chaves.next()) {
                            throw new SQLException(
                                "Não foi possível recuperar o ID do livro."
                            );
                        }

                        idLivro = chaves.getInt(1);
                    }
                }

                // 4. Confirma as duas operações
                conexao.commit();

                return idLivro;

            } catch (SQLException | RuntimeException e) {

                falha = e;

                // Desfaz as operações em caso de erro
                try {
                    conexao.rollback();
                } catch (SQLException erroRollback) {
                    e.addSuppressed(erroRollback);
                }

                throw e;

            } finally {

                // Restaura o estado original da conexão
                try {
                    conexao.setAutoCommit(autoCommitOriginal);

                } catch (SQLException erroRestauracao) {

                    if (falha != null) {
                        falha.addSuppressed(erroRestauracao);
                    } else {
                        throw erroRestauracao;
                    }
                }
            }
        }
    }
}

