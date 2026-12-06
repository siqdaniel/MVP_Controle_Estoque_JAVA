package br.com.estoque.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoSQLite {
    private static final String URL = "jdbc:sqlite:estoque.db";

    private ConexaoSQLite() {
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        inicializarTabela(conn);
        return conn;
    }

    private static void inicializarTabela(Connection conn) throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS produto (
                    codigo INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL CHECK (length(trim(nome)) > 0),
                    quantidade INTEGER NOT NULL CHECK (quantidade >= 0)
                );
                """;
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        }
    }
}