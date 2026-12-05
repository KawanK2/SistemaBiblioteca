# Conversões entre camadas

- **Tela → DTO de entrada:** `LivroController` lê os campos da `TelaPrincipal` e cria `LivroEntradaDTO`. A view não cria entidades nem valida regras de ISBN.
- **DTO de entrada → domínio:** `LivroService` valida os dados, cria `Isbn`, `Autor`, `Categoria` e `Livro`.
- **Domínio → banco:** `JdbcLivroDAO` transforma os objetos em parâmetros SQL e resolve os identificadores de autor e categoria.
- **Banco → domínio:** `JdbcLivroDAO` converte cada linha do `ResultSet` em `Livro`, `Autor` e `Categoria`.
- **Domínio → DTO de saída:** `LivroService` cria `LivroSaidaDTO` para a camada de apresentação.
- **DTO de saída → JTable:** `LivroTableModel` adapta a lista de `LivroSaidaDTO` às colunas da `JTable`.

`LivroDAO` define o contrato de persistência. `JdbcLivroDAO` implementa esse contrato com MySQL; `MemoriaLivroDAO` implementa o mesmo contrato em memória para testes. `Main` escolhe a implementação e injeta o serviço no controlador.
