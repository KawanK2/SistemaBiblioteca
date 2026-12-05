
package view;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class DialogoAutor extends JDialog {

    private JTextField campoNome;
    private JButton botaoSalvar;
    private JButton botaoCancelar;

    public DialogoAutor(JFrame telaPrincipal) {

        super(telaPrincipal, "Cadastrar autor", true);

        setSize(380, 170);
        setLocationRelativeTo(telaPrincipal);
        setResizable(false);

        JPanel painel = new JPanel(new BorderLayout(10, 10));
        painel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel rotulo = new JLabel("Nome do autor:");

        campoNome = new JTextField(25);

        JPanel painelCampo = new JPanel(new BorderLayout(5, 5));
        painelCampo.add(rotulo, BorderLayout.NORTH);
        painelCampo.add(campoNome, BorderLayout.CENTER);

        botaoSalvar = new JButton("Salvar");
        botaoCancelar = new JButton("Cancelar");

        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        painelBotoes.add(botaoCancelar);
        painelBotoes.add(botaoSalvar);

        painel.add(painelCampo, BorderLayout.CENTER);
        painel.add(painelBotoes, BorderLayout.SOUTH);

        setContentPane(painel);

        botaoCancelar.addActionListener(e -> dispose());
    }

    public String getNomeAutor() {
        return campoNome.getText().trim();
    }

    public JButton getBotaoSalvar() {
        return botaoSalvar;
    }
}

