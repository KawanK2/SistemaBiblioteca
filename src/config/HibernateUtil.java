package config;

import domain.*;
import org.hibernate.*;
import org.hibernate.boot.*;
import org.hibernate.boot.registry.*;

/** Inicializa uma única SessionFactory para toda a aplicação. */
public final class HibernateUtil {

    private static final SessionFactory SESSION_FACTORY = construirSessionFactory();

    private HibernateUtil() { }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    private static SessionFactory construirSessionFactory() {
        String url = System.getenv("DB_URL");
        String usuario = System.getenv("DB_USER");
        String senha = System.getenv("DB_PASSWORD");

        if (url == null || usuario == null || senha == null) {
            throw new IllegalStateException(
                "Configure DB_URL, DB_USER e DB_PASSWORD para iniciar o Hibernate."
            );
        }

        StandardServiceRegistry registro = new StandardServiceRegistryBuilder()
            .applySetting("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver")
            .applySetting("hibernate.connection.url", url)
            .applySetting("hibernate.connection.username", usuario)
            .applySetting("hibernate.connection.password", senha)
            .applySetting("hibernate.dialect", "org.hibernate.dialect.MySQLDialect")
            // O esquema já é criado pelo script SQL do projeto; o Hibernate apenas valida.
            .applySetting("hibernate.hbm2ddl.auto", "validate")
            // SQL visível somente no ambiente didático/desenvolvimento.
            .applySetting("hibernate.show_sql", "true")
            .applySetting("hibernate.format_sql", "true")
            .applySetting("hibernate.use_sql_comments", "true")
            .applySetting("hibernate.generate_statistics", "true")
            .build();

        try {
            SessionFactory fabrica = new MetadataSources(registro)
                .addAnnotatedClass(Livro.class)
                .addAnnotatedClass(Autor.class)
                .addAnnotatedClass(Categoria.class)
                .buildMetadata()
                .buildSessionFactory();

            Runtime.getRuntime().addShutdownHook(
                new Thread(HibernateUtil::encerrar, "hibernate-shutdown")
            );
            return fabrica;
        } catch (RuntimeException e) {
            StandardServiceRegistryBuilder.destroy(registro);
            throw new ExceptionInInitializerError(e);
        }
    }

    public static void encerrar() {
        if (SESSION_FACTORY != null && !SESSION_FACTORY.isClosed()) {
            SESSION_FACTORY.close();
        }
    }
}
