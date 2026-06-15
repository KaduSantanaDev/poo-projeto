package br.edu.biblioteca.dao;

import br.edu.biblioteca.exception.DAOException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {

    private ConnectionFactory() {}

    public static Connection get() throws DAOException {
        String host = envOrDefault("DB_HOST", "localhost");
        String port = envOrDefault("DB_PORT", "5432");
        String db   = envOrDefault("DB_NAME", "biblioteca");
        String user = envOrDefault("DB_USER", "biblioteca");
        String pass = envOrDefault("DB_PASSWORD", "biblioteca");

        String url = "jdbc:postgresql://" + host + ":" + port + "/" + db;
        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (SQLException e) {
            throw new DAOException("Falha ao conectar ao banco em " + url, e);
        }
    }

    private static String envOrDefault(String chave, String padrao) {
        String valor = System.getenv(chave);
        return (valor == null || valor.isBlank()) ? padrao : valor;
    }
}
