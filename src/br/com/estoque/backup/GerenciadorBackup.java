package br.com.estoque.backup;

import br.com.estoque.dao.ProdutoDAO;
import br.com.estoque.model.Produto;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class GerenciadorBackup {
    private final ProdutoDAO produtoDAO;
    
    private BackupStrategy strategy;

    public GerenciadorBackup(ProdutoDAO produtoDAO, BackupStrategy strategy) {
        this.produtoDAO = produtoDAO;
        this.strategy = strategy;
    }

    public void setStrategy(BackupStrategy strategy) {
        this.strategy = strategy;
    }

    public BackupStrategy getStrategy() {
        return strategy;
    }

    public int realizarBackup(File arquivoDestino) throws SQLException, IOException {
        if (strategy == null) {
            throw new IllegalStateException("Nenhuma estratégia de backup foi definida.");
        }
        List<Produto> todosProdutos = produtoDAO.listarTodos();
        strategy.exportar(todosProdutos, arquivoDestino);
        return todosProdutos.size();
    }
}