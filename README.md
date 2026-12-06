# Sistema de Controle de Estoque — Java Swing + SQLite

Aplicação desktop desenvolvida em **Java** utilizando **Programação Orientada a Objetos (POO)**, interface gráfica em **Java Swing**, persistência relacional em **SQLite** via JDBC e exportação de backup em arquivo **texto** e **binário**.

---

## 1. Requisitos Atendidos

* **Cadastro de Produtos:** Inclusão de novos produtos com nome obrigatório e quantidade inicial maior ou igual a zero (`quantidade >= 0`).
* **Atualização de Estoque:** Alteração permitida **exclusivamente** na quantidade em estoque de um produto existente (`quantidade >= 0`).
* **Exclusão de Produtos:** Remoção de produtos cadastrados mediante confirmação do usuário.
* **Listagem Geral:** Exibição de todos os produtos cadastrados (código, nome e quantidade em estoque).
* **Listagem de Estoque Baixo:** Filtro específico para produtos com **menos de 10 itens em estoque** (`quantidade < 10`), apresentando código, nome e quantidade.
* **Backup em Arquivo:** Exportação de todos os produtos cadastrados para arquivo de **texto** (`.txt` / `.csv`) ou **binário** (`.dat`), acionável diretamente pela interface gráfica.

---

## 2. Arquitetura e Processo de Desenvolvimento

O sistema foi projetado de forma modular em camadas seguindo os princípios de encapsulamento, responsabilidade única e baixo acoplamento:

```text
ControleEstoque/
├── docs/
│   └── evidencias/                 # Capturas de tela dos testes funcionais
│       ├── Itens_Cadastrados.PNG
│       ├── Produto_Sem_Nome.PNG
│       ├── Cadastrando_Quantidade_Negativa.PNG
│       ├── Atualizando_Quantidade.PNG
│       ├── Atualizacao_Invalida.PNG
│       ├── Estoque_Baixo.PNG
│       ├── Processo_Exclusao.PNG
│       ├── Produto_Excluido.PNG
│       ├── backup_texto.PNG
│       └── backup_binario.PNG
├── sql/
│   └── schema.sql                  # Script SQL de criação da tabela e restrições
├── lib/
│   └── sqlite-jdbc-<versao>.jar    # Driver JDBC do SQLite
├── src/
│   └── br/com/estoque/
│       ├── Main.java               # Ponto de entrada da aplicação Swing
│       ├── model/
│       │   └── Produto.java        # Entidade de domínio (Serializable)
│       ├── dao/
│       │   ├── ConexaoSQLite.java  # Gerenciamento de conexão e inicialização do schema
│       │   └── ProdutoDAO.java     # Operações CRUD e consultas SQL com PreparedStatement
│       ├── service/
│       │   └── ProdutoService.java # Regras de negócio e validações de entrada
│       ├── backup/
│       │   ├── BackupProdutoStrategy.java # Interface do padrão Strategy para backup
│       │   ├── BackupTexto.java           # Exportação em formato texto UTF-8
│       │   ├── BackupBinario.java         # Exportação em formato binário serializado
│       │   └── GerenciadorBackup.java     # Orquestração da geração de backup
│       └── view/
│           └── JanelaPrincipal.java # Interface gráfica Swing
└── README.md
```

### Etapas de Construção
1. **Modelagem de Dados e Script SQL:** Definição da tabela `produto` com chave primária autoincremental (`codigo`), restrição de nome não vazio (`CHECK (length(trim(nome)) > 0)`) e estoque não negativo (`CHECK (quantidade >= 0)`).
2. **Camada de Modelo (`model.Produto`):** Encapsulamento dos atributos `codigo`, `nome` e `quantidade`, validação no modificador de quantidade e implementação de `Serializable`.
3. **Camada de Persistência e Regras (`dao` e `service`):** Implementação de `ConexaoSQLite`, `ProdutoDAO` (com `PreparedStatement` e `try-with-resources`) e `ProdutoService` para centralizar as validações de inclusão, atualização e exclusão.
4. **Módulo de Backup (`backup`):** Uso do padrão **Strategy** para permitir exportar os registros tanto em formato texto quanto binário sem acoplamento com a interface gráfica.
5. **Interface Gráfica (`view.JanelaPrincipal`):** Desenvolvimento da janela principal em Java Swing com formulários de cadastro, atualização de quantidade, exclusão com diálogo de confirmação, tabela dinâmica (`JTable`) e seletor de arquivo (`JFileChooser`) para backup.

---

## 3. Instruções de Configuração e Execução

### Pré-requisitos
* **Java Development Kit (JDK)** 17 ou superior instalado.
* Driver **SQLite JDBC** (`sqlite-jdbc-*.jar`) presente na pasta `lib/` do projeto.

### Executando pelo Visual Studio Code
1. Abra a pasta raiz `ControleEstoque` no **VS Code** (com o *Extension Pack for Java* instalado).
2. No painel **JAVA PROJECTS**, verifique se o arquivo `lib/sqlite-jdbc-*.jar` consta em **Referenced Libraries** (caso contrário, clique em `+` e adicione-o).
3. Abra o arquivo `src/br/com/estoque/Main.java` e clique em **Run** acima do método `main`.
4. Na primeira execução, o banco de dados `estoque.db` será criado automaticamente na raiz do projeto (ou você pode executar manualmente o script `sql/schema.sql`).

### Executando via Terminal

* **Windows (PowerShell):**
  ```powershell
  mkdir bin -Force
  javac -encoding UTF-8 -cp "lib/*" -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
  java -cp "bin;lib/*" br.com.estoque.Main
  ```

* **Linux / macOS:**
  ```bash
  mkdir -p bin
  javac -encoding UTF-8 -cp "lib/*" -d bin $(find src -name "*.java")
  java -cp "bin:lib/*" br.com.estoque.Main
  ```

---

## 4. Evidências de Testes Funcionais



### 4.1. Cadastro de Produtos e Validações
* **Listagem após cadastros válidos** (exibindo código, nome e quantidade em estoque, inclusive quantidade `0`):
  ![Itens Cadastrados](docs/evidencias/Itens_Cadastrados.PNG)

* **Bloqueio ao tentar cadastrar produto sem nome:**
  ![Validação Produto Sem Nome](docs/evidencias/Produto_Sem_Nome.PNG)

* **Bloqueio ao tentar cadastrar produto com quantidade negativa (`-1`):**
  ![Validação Quantidade Negativa no Cadastro](docs/evidencias/Cadastrando_Quantidade_Negativa.PNG)

---

### 4.2. Atualização da Quantidade em Estoque e Validações
* **Atualização válida da quantidade em estoque** (alterando apenas a quantidade do produto selecionado):
  ![Atualização de Quantidade](docs/evidencias/Atualizando_Quantidade.PNG)

* **Bloqueio ao tentar atualizar para quantidade negativa (`-1`):**
  ![Validação Quantidade Negativa na Atualização](docs/evidencias/Atualizacao_Invalida.PNG)

---

### 4.3. Listagem de Produtos com Estoque Baixo (`< 10` itens)
* **Filtro exibindo exclusivamente os produtos com menos de 10 unidades em estoque:**
  ![Listagem Estoque Abaixo de 10](docs/evidencias/Estoque_Baixo.PNG)

---

### 4.4. Exclusão de Produtos
* **Diálogo de confirmação antes da exclusão:**
  ![Confirmação de Exclusão](docs/evidencias/Processo_Exclusao.PNG)

* **Confirmação de sucesso e atualização imediata da tabela:**
  ![Produto Excluído](docs/evidencias/Produto_Excluido.PNG)

---

### 4.5. Backup do Estoque para Arquivo (Texto e Binário)
* **Exportação em formato Texto (`backup_estoque.txt`):**
  ![Backup em Formato Texto](docs/evidencias/backup_texto.PNG)

* **Exportação em formato Binário (`backup_estoque.dat`):**
  ![Backup em Formato Binário](docs/evidencias/backup_binario.PNG)