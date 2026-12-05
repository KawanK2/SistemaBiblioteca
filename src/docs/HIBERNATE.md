# Etapas Hibernate — SistemaBiblioteca

## Versões e dependências

- Java 21
- Hibernate ORM 7.4.17.Final
- Jakarta Persistence 3.2 (dependência transitiva do Hibernate)
- MySQL Connector/J 9.0.0

As dependências são declaradas em `pom.xml`. O Maven resolve também as dependências transitivas do Hibernate. O projeto deixa de usar `module-info.java` e utiliza o classpath para evitar configuração manual dos módulos transitivos.

## Configuração do banco

Configure no ambiente de execução da aplicação:

- `DB_URL=jdbc:mysql://localhost:3306/sistema_biblioteca`
- `DB_USER=usuario_do_mysql`
- `DB_PASSWORD=senha_do_mysql`

As credenciais não ficam no código nem no arquivo de configuração versionado.

## Esquema

O esquema continua sendo criado pelo script SQL já utilizado no projeto. A propriedade `hibernate.hbm2ddl.auto=validate` faz o Hibernate validar o esquema na inicialização, sem criar, alterar ou apagar tabelas automaticamente.

Entidades mapeadas:

- `domain.Livro` → `livros`
- `domain.Autor` → `autores`
- `domain.Categoria` → `categorias`
- `vo.Isbn` → valor incorporado na coluna `livros.isbn`

`Livro` possui duas associações `@ManyToOne(fetch = LAZY)` para `Autor` e `Categoria`. As consultas da tela usam `join fetch` para trazer as duas associações na mesma consulta e evitar N+1 e acesso lazy depois do fechamento da sessão.

## SessionFactory e transações

`config.HibernateUtil` cria uma única `SessionFactory` durante a primeira inicialização. Cada operação de `HibernateLivroDAO` abre uma `Session`, inicia uma transação, confirma com `commit()` ou executa `rollback()` em caso de falha e fecha a sessão com try-with-resources. A fábrica é encerrada no shutdown da aplicação.

## SQL de desenvolvimento

`hibernate.show_sql`, `hibernate.format_sql` e `hibernate.use_sql_comments` estão habilitados para a atividade didática. Eles exibem os comandos SQL, mas não registram as variáveis de ambiente nem as credenciais.

Execute `app.HibernateConsultaAssociacoesTest` para observar no console o SELECT com JOIN entre livros, autores e categorias.

## Teste de integração

Execute `app.HibernateLivroDAOTest` como Java Application, com as três variáveis de ambiente configuradas. O teste exige que `Machado de Assis` e `Literatura` existam no banco. Ele cadastra um ISBN de teste, consulta as associações após a sessão ser fechada, provoca uma tentativa de ISBN duplicado para testar a falha transacional, atualiza e remove o registro de teste.

## Comparação JDBC x Hibernate

- JDBC (`JdbcLivroDAO`): SQL, parâmetros, `Connection`, `PreparedStatement`, `ResultSet`, commit/rollback e mapeamento são explícitos no código.
- Hibernate (`HibernateLivroDAO`): o mapeamento objeto-relacional e a geração de SQL são feitos pelo ORM; o código trabalha com entidades, HQL, `Session` e `Transaction`.
- As duas implementações respeitam o mesmo contrato `LivroDAO`; a escolha é feita na composição da aplicação (`Main`).
- Ambas devem devolver `Livro` com `Autor` e `Categoria` disponíveis para a tela. No Hibernate isso é garantido por `join fetch` nas consultas de listagem e pesquisa.
