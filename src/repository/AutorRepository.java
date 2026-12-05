package repository;

import java.sql.*;
import config.*;
import domain.*;
import java.util.*;

public class AutorRepository {
    public List<Autor> listarTodos() {
        List<Autor> autores = new ArrayList<>();
        String sql = "SELECT nome FROM autores ORDER BY nome";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) autores.add(new Autor(rs.getString("nome")));
            return autores;
        } catch (SQLException e) {
            throw new ErroRepositorio("Falha ao listar autores.", e);
        }
    }

    public boolean inserir(Autor autor) {
        String sql = "INSERT INTO autores (nome) VALUES (?)";
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, autor.getNome());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            if ("23000".equals(e.getSQLState()))
                throw new ErroRepositorio("AUTOR_DUPLICADO", e);
            throw new ErroRepositorio("Falha ao cadastrar autor.", e);
        }
    }
}
