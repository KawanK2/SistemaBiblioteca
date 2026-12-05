package config;

import java.sql.*;

public class Conexao {

    public static Connection getConexao() throws SQLException {

        String url = System.getenv("DB_URL");
        String usuario = System.getenv("DB_USER");
        String senha = System.getenv("DB_PASSWORD");

        if (url == null || usuario == null || senha == null) {
            throw new IllegalStateException(
                "Configure as variáveis de ambiente do banco de dados."
            );
        }

        return DriverManager.getConnection(url, usuario, senha);
    }
}