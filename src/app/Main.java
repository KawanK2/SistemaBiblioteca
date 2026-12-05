package app;

import config.*;
import controller.*;
import javax.swing.*;
import repository.*;
import service.*;
import view.*;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            TelaPrincipal tela = new TelaPrincipal();
            AutorRepository autorRepository = new AutorRepository();
            // A SessionFactory é criada uma única vez e compartilhada pela aplicação.
            HibernateUtil.getSessionFactory();
            LivroService livroService = new LivroService(new HibernateLivroDAO());
            AutorController autorController = new AutorController(autorRepository);
            new LivroController(tela, livroService, autorRepository, autorController);
            new NavegacaoController(tela);
            tela.setLocationRelativeTo(null);
            tela.setVisible(true);
        });
    }
}
