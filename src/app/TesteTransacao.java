package app;

import config.*;
import domain.*;
import repository.*;

import java.sql.*;

public class TesteTransacao {
    public static void main(String[] args) {
        JdbcLivroDAO dao = new JdbcLivroDAO();
        String nomeCategoria = "Categoria Teste Rollback";
        Categoria categoria = new Categoria(nomeCategoria);
        Livro livro = new Livro("Livro de Teste da Transação", "9788535910663",
            new Autor("Machado de Assis"), categoria);

        try {
            dao.cadastrarCategoriaELivro(categoria, livro);
            System.out.println("Transação concluída inesperadamente.");
        } catch (RuntimeException e) {
            System.out.println("Falha esperada durante a inserção do livro.");
            System.out.println("A transação foi desfeita.");
        }

        String sql = "SELECT COUNT(*) FROM categorias WHERE nome = ?";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomeCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0)
                    System.out.println("TESTE APROVADO: categoria não foi persistida.");
                else
                    System.out.println("TESTE FALHOU: categoria permaneceu no banco.");
            }
        } catch (SQLException e) {
            System.out.println("Não foi possível verificar o rollback.");
        }
    }
}
