package br.com.estoque.view;

import br.com.estoque.backup.BackupBinario;
import br.com.estoque.backup.BackupTexto;
import br.com.estoque.backup.GerenciadorBackup;
import br.com.estoque.dao.ProdutoDAO;
import br.com.estoque.model.Produto;
import br.com.estoque.service.ProdutoService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class JanelaPrincipal extends JFrame {

    private final ProdutoService produtoService;
    private final GerenciadorBackup gerenciadorBackup;

    // Campos de cadastro
    private final JTextField txtNomeCadastro = new JTextField(20);
    private final JTextField txtQuantidadeCadastro = new JTextField(8);

    // Campos de atualização (apenas quantidade) e exclusão
    private final JTextField txtCodigoOperacao = new JTextField(8);
    private final JTextField txtNovaQuantidade = new JTextField(8);

    // Backup
    private final JComboBox<String> cmbFormatoBackup = new JComboBox<>(new String[]{
            "Texto (.txt / .csv)",
            "Binário (.dat)"
    });

    // Tabela e controle de visualização
    private final DefaultTableModel modeloTabela;
    private final JTable tabelaProdutos;
    private final JLabel lblStatusListagem = new JLabel("Exibindo: Todos os produtos");
    private boolean modoApenasEstoqueBaixo = false;

    public JanelaPrincipal() {
        super("Controle de Estoque - Java Swing + SQLite");

        ProdutoDAO produtoDAO = new ProdutoDAO();
        this.produtoService = new ProdutoService(produtoDAO);
        this.gerenciadorBackup = new GerenciadorBackup(produtoDAO, new BackupTexto());

        String[] colunas = {"Código", "Nome do Produto", "Quantidade em Estoque"};
        this.modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        this.tabelaProdutos = new JTable(modeloTabela);
        this.tabelaProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        configurarJanela();
        montarLayout();
        configurarEventos();
        carregarTabelaTodos();
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 560);
        setLocationRelativeTo(null);
    }

    private void montarLayout() {
        setLayout(new BorderLayout(10, 10));

        JPanel painelTopo = new JPanel(new BorderLayout(8, 8));
        painelTopo.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        painelTopo.add(criarPainelCadastro(), BorderLayout.NORTH);
        painelTopo.add(criarPainelAtualizacaoExclusao(), BorderLayout.CENTER);

        add(painelTopo, BorderLayout.NORTH);
        add(criarPainelCentroTabela(), BorderLayout.CENTER);
        add(criarPainelRodapeAcoes(), BorderLayout.SOUTH);
    }

    private JPanel criarPainelCadastro() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Cadastrar Novo Produto"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        painel.add(new JLabel("Nome do Produto:"), gbc);

        gbc.gridx = 1;
        painel.add(txtNomeCadastro, gbc);

        gbc.gridx = 2;
        painel.add(new JLabel("Quantidade Inicial:"), gbc);

        gbc.gridx = 3;
        painel.add(txtQuantidadeCadastro, gbc);

        JButton btnCadastrar = new JButton("Cadastrar Produto");
        btnCadastrar.addActionListener(e -> acaoCadastrar());

        gbc.gridx = 4;
        painel.add(btnCadastrar, gbc);

        return painel;
    }

    private JPanel criarPainelAtualizacaoExclusao() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Atualizar Quantidade em Estoque / Excluir Produto"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        painel.add(new JLabel("Código do Produto:"), gbc);

        gbc.gridx = 1;
        painel.add(txtCodigoOperacao, gbc);

        gbc.gridx = 2;
        painel.add(new JLabel("Nova Quantidade:"), gbc);

        gbc.gridx = 3;
        painel.add(txtNovaQuantidade, gbc);

        JButton btnAtualizar = new JButton("Atualizar Quantidade");
        btnAtualizar.addActionListener(e -> acaoAtualizarQuantidade());

        JButton btnExcluir = new JButton("Excluir Produto");
        btnExcluir.addActionListener(e -> acaoExcluir());

        gbc.gridx = 4;
        painel.add(btnAtualizar, gbc);

        gbc.gridx = 5;
        painel.add(btnExcluir, gbc);

        return painel;
    }

    private JPanel criarPainelCentroTabela() {
        JPanel painel = new JPanel(new BorderLayout(6, 6));
        painel.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JPanel cabecalhoTabela = new JPanel(new BorderLayout());
        cabecalhoTabela.add(lblStatusListagem, BorderLayout.WEST);

        JPanel botoesListagem = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        JButton btnListarTodos = new JButton("Listar Todos os Produtos");
        btnListarTodos.addActionListener(e -> carregarTabelaTodos());

        JButton btnEstoqueBaixo = new JButton("Estoque Abaixo de 10 (< 10)");
        btnEstoqueBaixo.addActionListener(e -> carregarTabelaEstoqueBaixo());

        botoesListagem.add(btnListarTodos);
        botoesListagem.add(btnEstoqueBaixo);
        cabecalhoTabela.add(botoesListagem, BorderLayout.EAST);

        painel.add(cabecalhoTabela, BorderLayout.NORTH);
        painel.add(new JScrollPane(tabelaProdutos), BorderLayout.CENTER);

        return painel;
    }

    private JPanel criarPainelRodapeAcoes() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        painel.setBorder(BorderFactory.createTitledBorder("Backup do Estoque para Arquivo"));

        painel.add(new JLabel("Formato do Backup:"));
        painel.add(cmbFormatoBackup);

        JButton btnBackup = new JButton("Realizar Backup");
        btnBackup.addActionListener(e -> acaoRealizarBackup());
        painel.add(btnBackup);

        return painel;
    }

    private void configurarEventos() {
        tabelaProdutos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int linha = tabelaProdutos.getSelectedRow();
                if (linha >= 0) {
                    Object codigoObj = modeloTabela.getValueAt(linha, 0);
                    Object quantidadeObj = modeloTabela.getValueAt(linha, 2);
                    txtCodigoOperacao.setText(String.valueOf(codigoObj));
                    txtNovaQuantidade.setText(String.valueOf(quantidadeObj));
                }
            }
        });
    }

    private void acaoCadastrar() {
        try {
            String nome = txtNomeCadastro.getText();
            int quantidade = parseInteiro(txtQuantidadeCadastro.getText(), "Quantidade inicial");

            produtoService.cadastrarProduto(nome, quantidade);

            txtNomeCadastro.setText("");
            txtQuantidadeCadastro.setText("");
            txtNomeCadastro.requestFocusInWindow();

            atualizarListagemAtiva();
            JOptionPane.showMessageDialog(this, "Produto cadastrado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            exibirErro(ex.getMessage());
        } catch (SQLException ex) {
            exibirErro("Erro ao cadastrar produto no banco de dados: " + ex.getMessage());
        }
    }

    private void acaoAtualizarQuantidade() {
        try {
            int codigo = parseInteiro(txtCodigoOperacao.getText(), "Código do produto");
            int novaQuantidade = parseInteiro(txtNovaQuantidade.getText(), "Nova quantidade");

            produtoService.atualizarQuantidade(codigo, novaQuantidade);

            atualizarListagemAtiva();
            JOptionPane.showMessageDialog(this, "Quantidade em estoque atualizada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalArgumentException ex) {
            exibirErro(ex.getMessage());
        } catch (SQLException ex) {
            exibirErro("Erro ao atualizar quantidade no banco de dados: " + ex.getMessage());
        }
    }

    private void acaoExcluir() {
        try {
            int codigo = parseInteiro(txtCodigoOperacao.getText(), "Código do produto");

            int confirmacao = JOptionPane.showConfirmDialog(
                    this,
                    "Deseja realmente excluir o produto de código " + codigo + "?",
                    "Confirmar Exclusão",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmacao == JOptionPane.YES_OPTION) {
                produtoService.excluirProduto(codigo);
                txtCodigoOperacao.setText("");
                txtNovaQuantidade.setText("");
                atualizarListagemAtiva();
                JOptionPane.showMessageDialog(this, "Produto excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            exibirErro(ex.getMessage());
        } catch (SQLException ex) {
            exibirErro("Erro ao excluir produto no banco de dados: " + ex.getMessage());
        }
    }

    private void acaoRealizarBackup() {
        boolean binario = cmbFormatoBackup.getSelectedIndex() == 1;
        gerenciadorBackup.setStrategy(binario ? new BackupBinario() : new BackupTexto());

        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Salvar Backup do Estoque");
        seletor.setSelectedFile(new File(binario ? "backup_estoque.dat" : "backup_estoque.txt"));

        int resultado = seletor.showSaveDialog(this);
        if (resultado == JFileChooser.APPROVE_OPTION) {
            File arquivoEscolhido = seletor.getSelectedFile();
            if (binario && !arquivoEscolhido.getName().contains(".")) {
                arquivoEscolhido = new File(arquivoEscolhido.getAbsolutePath() + ".dat");
            } else if (!binario && !arquivoEscolhido.getName().contains(".")) {
                arquivoEscolhido = new File(arquivoEscolhido.getAbsolutePath() + ".txt");
            }

            try {
                int totalExportado = gerenciadorBackup.realizarBackup(arquivoEscolhido);
                JOptionPane.showMessageDialog(
                        this,
                        "Backup concluído com sucesso!\nTotal de produtos exportados: " + totalExportado +
                                "\nArquivo: " + arquivoEscolhido.getAbsolutePath(),
                        "Backup Realizado",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } catch (Exception ex) {
                exibirErro("Falha ao realizar o backup: " + ex.getMessage());
            }
        }
    }

    private void carregarTabelaTodos() {
        try {
            modoApenasEstoqueBaixo = false;
            lblStatusListagem.setText("Exibindo: Todos os produtos");
            preencherTabela(produtoService.listarTodos());
        } catch (SQLException ex) {
            exibirErro("Erro ao listar produtos: " + ex.getMessage());
        }
    }

    private void carregarTabelaEstoqueBaixo() {
        try {
            modoApenasEstoqueBaixo = true;
            lblStatusListagem.setText("Exibindo: Produtos com menos de 10 itens em estoque (< 10)");
            preencherTabela(produtoService.listarEstoqueBaixo());
        } catch (SQLException ex) {
            exibirErro("Erro ao listar produtos com estoque baixo: " + ex.getMessage());
        }
    }

    private void atualizarListagemAtiva() {
        if (modoApenasEstoqueBaixo) {
            carregarTabelaEstoqueBaixo();
        } else {
            carregarTabelaTodos();
        }
    }

    private void preencherTabela(List<Produto> produtos) {
        modeloTabela.setRowCount(0);
        for (Produto p : produtos) {
            modeloTabela.addRow(new Object[]{
                    p.getCodigo(),
                    p.getNome(),
                    p.getQuantidade()
            });
        }
    }

    private int parseInteiro(String texto, String nomeCampo) {
        if (texto == null || texto.trim().isEmpty()) {
            throw new IllegalArgumentException("O campo '" + nomeCampo + "' é obrigatório.");
        }
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("O campo '" + nomeCampo + "' deve ser um número inteiro válido.");
        }
    }

    private void exibirErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}