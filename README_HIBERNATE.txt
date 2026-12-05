SISTEMA BIBLIOTECA — VERSÃO COM HIBERNATE

REQUISITOS
- JDK 21
- Eclipse com suporte Maven (m2e)
- MySQL e banco sistema_biblioteca já criado com as tabelas autores, categorias e livros

DEPENDÊNCIAS
O projeto agora possui pom.xml. O Maven baixa Hibernate ORM 7.4.17.Final e MySQL Connector/J 9.0.0, além das dependências transitivas.

IMPORTAÇÃO NO ECLIPSE
1. Extraia o ZIP.
2. No Eclipse, selecione File > Import > Maven > Existing Maven Projects.
3. Selecione a pasta SistemaBiblioteca extraída e conclua a importação.
4. Clique com o botão direito no projeto > Maven > Update Project.
5. Aguarde o download das dependências e confira se Project > Build Automatically está ativo.

VARIÁVEIS DE AMBIENTE
Na Run Configuration de Main e de cada teste que acessa MySQL, configure:
DB_URL=jdbc:mysql://localhost:3306/sistema_biblioteca
DB_USER=seu_usuario
DB_PASSWORD=sua_senha

EXECUÇÃO
- app.Main: abre a aplicação usando HibernateLivroDAO para livros.
- app.HibernateLivroDAOTest: teste de integração CRUD, associações e rollback. Exige Machado de Assis e Literatura cadastrados.
- app.HibernateConsultaAssociacoesTest: imprime livros, autores e categorias e permite observar o SQL JOIN no console.
- app.JdbcLivroDAOTest: mantém o teste da implementação JDBC.

IMPORTANTE
- O arquivo module-info.java foi removido para usar o classpath Maven e evitar configuração manual de todos os módulos transitivos do Hibernate.
- O esquema não é criado automaticamente. HibernateUtil usa hibernate.hbm2ddl.auto=validate: o Hibernate apenas valida as tabelas e colunas existentes.
- A SessionFactory é criada uma vez e fechada no encerramento da aplicação.
- As sessões e transações ficam dentro de HibernateLivroDAO; a view não recebe Session.
- O SQL está habilitado para desenvolvimento didático. As credenciais vêm de variáveis de ambiente e não são impressas.
