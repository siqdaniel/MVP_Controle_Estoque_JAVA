package br.com.estoque.backup;

import br.com.estoque.model.Produto;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class BackupTexto implements BackupStrategy {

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

        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(arquivoDestino), StandardCharsets.UTF_8))) {

            writer.write("codigo;nome;quantidade");
            writer.newLine();

            for (Produto p : produtos) {
                String nomeLimpo = p.getNome() == null ? "" : p.getNome().replace(";", " ").trim();
                writer.write(p.getCodigo() + ";" + nomeLimpo + ";" + p.getQuantidade());
                writer.newLine();
            }
        }
    }

    @Override
    public String getDescricaoFormato() {
        return "Arquivo de Texto (*.txt, *.csv)";
    }
}