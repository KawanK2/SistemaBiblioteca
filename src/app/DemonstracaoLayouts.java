	package app;

import java.awt.*;
import javax.swing.*;

public class DemonstracaoLayouts {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            criarBorderLayout();
            criarGridLayout();
            criarLayoutNulo();
        });
    }

    private static void criarBorderLayout() {

        JFrame janela = new JFrame("Demonstração - BorderLayout");
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        janela.setSize(450, 300);
        janela.setLocation(100, 100);

        janela.setLayout(new BorderLayout(5, 5));

        janela.add(new JButton("NORTE"), BorderLayout.NORTH);
        janela.add(new JButton("SUL"), BorderLayout.SOUTH);
        janela.add(new JButton("LESTE"), BorderLayout.EAST);
        janela.add(new JButton("OESTE"), BorderLayout.WEST);
        janela.add(new JButton("CENTRO"), BorderLayout.CENTER);

        janela.setVisible(true);
    }

    // Demonstração do GridLayout
    private static void criarGridLayout() {

        JFrame janela = new JFrame("Demonstração - GridLayout");
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        janela.setSize(450, 300);
        janela.setLocation(580, 100);

        janela.setLayout(new GridLayout(2, 3, 5, 5));

        for (int i = 1; i <= 6; i++) {
            janela.add(new JButton("Botão " + i));
        }

        janela.setVisible(true);
    }

    // Demonstração do layout nulo
    private static void criarLayoutNulo() {

        JFrame janela = new JFrame("Demonstração - Layout Nulo");
        janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        janela.setSize(450, 300);
        janela.setLocation(350, 430);

        JPanel painel = new JPanel();
        painel.setLayout(null);

        JButton botao1 = new JButton("Botão 1");
        botao1.setBounds(20, 20, 120, 30);

        JButton botao2 = new JButton("Botão 2");
        botao2.setBounds(180, 80, 120, 30);

        JButton botao3 = new JButton("Botão 3");
        botao3.setBounds(80, 160, 120, 30);

        painel.add(botao1);
        painel.add(botao2);
        painel.add(botao3);

        janela.add(painel);
        janela.setVisible(true);
    }
}

