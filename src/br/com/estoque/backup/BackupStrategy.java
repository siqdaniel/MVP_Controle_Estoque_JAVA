package br.com.estoque.backup;

import br.com.estoque.model.Produto;
import java.io.File;
import java.io.IOException;
import java.util.List;

public interface BackupStrategy {
    void exportar(List<Produto> produtos, File arquivoDestino) throws IOException;

    String getDescricaoFormato();
}