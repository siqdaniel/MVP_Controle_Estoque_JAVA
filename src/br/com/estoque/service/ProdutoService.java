package br.com.estoque.service;

import br.com.estoque.dao.ProdutoDAO;
import br.com.estoque.model.Produto;
import java.sql.SQLException;
import java.util.List;

public class ProdutoService {
    private final ProdutoDAO produtoDAO;

    public ProdutoService() {
        this.produtoDAO = new ProdutoDAO();
    }

    public ProdutoService(ProdutoDAO produtoDAO) {
        this.produtoDAO = produtoDAO;
    }

    public void cadastrarProduto(String nome, int quantidade) throws SQLException {
        validarInclusao(nome, quantidade);
        Produto produto = new Produto(nome.trim(), quantidade);
        produtoDAO.inserir(produto);
    }

    public void atualizarQuantidade(int codigo, int novaQuantidade) throws SQLException {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código do produto inválido.");
        }
        validarQuantidade(novaQuantidade);
        produtoDAO.atualizarQuantidade(codigo, novaQuantidade);
    }

    public void excluirProduto(int codigo) throws SQLException {
        if (codigo <= 0) {
            throw new IllegalArgumentException("Código do produto inválido para exclusão.");
        }
        produtoDAO.excluir(codigo);
    }

    public List<Produto> listarTodos() throws SQLException {
        return produtoDAO.listarTodos();
    }

    public List<Produto> listarEstoqueBaixo() throws SQLException {
        return produtoDAO.listarAbaixoDeDez();
    }

    public void validarInclusao(String nome, int quantidade) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }
        validarQuantidade(quantidade);
    }

    public void validarQuantidade(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade em estoque deve ser maior ou igual a zero.");
        }
    }
}