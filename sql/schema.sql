-- Criação da tabela de produtos para controle de estoque
CREATE TABLE IF NOT EXISTS produto (
    codigo INTEGER PRIMARY KEY AUTOINCREMENT,
    nome TEXT NOT NULL CHECK (length(trim(nome)) > 0),
    quantidade INTEGER NOT NULL CHECK (quantidade >= 0)
);

-- Índice opcional para acelerar consultas de produtos com estoque baixo (< 10)
CREATE INDEX IF NOT EXISTS idx_produto_quantidade ON produto (quantidade);