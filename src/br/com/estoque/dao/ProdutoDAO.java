package br.com.estoque.dao;

import br.com.estoque.model.Produto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDAO {

    public void inserir(Produto produto) throws SQLException {
        if (produto == null) {
            throw new IllegalArgumentException("O produto não pode ser nulo.");
        }
        if (produto.getNome() == null || produto.getNome().trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }
        if (produto.getQuantidade() < 0) {
            throw new IllegalArgumentException("A quantidade em estoque deve ser maior ou igual a zero.");
        }

        String sql = "INSERT INTO produto (nome, quantidade) VALUES (?, ?)";

        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, produto.getNome().trim());
            stmt.setInt(2, produto.getQuantidade());
            stmt.executeUpdate();
        }
    }

    public void atualizarQuantidade(int codigo, int novaQuantidade) throws SQLException {
        if (novaQuantidade < 0) {
            throw new IllegalArgumentException("A quantidade em estoque deve ser maior ou igual a zero.");
        }

        String sql = "UPDATE produto SET quantidade = ? WHERE codigo = ?";

        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, novaQuantidade);
            stmt.setInt(2, codigo);
            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new IllegalArgumentException("Nenhum produto encontrado com o código informado: " + codigo);
            }
        }
    }

    public void excluir(int codigo) throws SQLException {
        String sql = "DELETE FROM produto WHERE codigo = ?";

        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, codigo);
            int linhasAfetadas = stmt.executeUpdate();

            if (linhasAfetadas == 0) {
                throw new IllegalArgumentException("Nenhum produto encontrado com o código informado: " + codigo);
            }
        }
    }

    public List<Produto> listarTodos() throws SQLException {
        String sql = "SELECT codigo, nome, quantidade FROM produto ORDER BY codigo";
        return buscarProdutos(sql);
    }

    public List<Produto> listarAbaixoDeDez() throws SQLException {
        String sql = "SELECT codigo, nome, quantidade FROM produto WHERE quantidade < 10 ORDER BY quantidade ASC, codigo ASC";
        return buscarProdutos(sql);
    }

    private List<Produto> buscarProdutos(String sql) throws SQLException {
        List<Produto> produtos = new ArrayList<>();

        try (Connection conn = ConexaoSQLite.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Produto produto = new Produto(
                        rs.getInt("codigo"),
                        rs.getString("nome"),
                        rs.getInt("quantidade")
                );
                produtos.add(produto);
            }
        }

        return produtos;
    }
}