package br.com.estoque.backup;

import br.com.estoque.model.Produto;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class BackupBinario implements BackupStrategy {

    @Override
    public void exportar(List<Produto> produtos, File arquivoDestino) throws IOException {
        if (produtos == null) {
            throw new IllegalArgumentException("A lista de produtos não pode ser nula.");
        }
        if (arquivoDestino == null) {
            throw new IllegalArgumentException("O arquivo de destino não pode ser nulo.");
        }

        File pai = arquivoDestino.getParentFile();
        if (pai != null && !pai.exists()) {
            pai.mkdirs();
        }

        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(arquivoDestino)))) {

            oos.writeObject(new ArrayList<>(produtos));
        }
    }

    @Override
    public String getDescricaoFormato() {
        return "Arquivo Binário (*.dat, *.bin)";
    }
}