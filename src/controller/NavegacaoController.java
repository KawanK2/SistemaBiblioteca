package controller;

import java.awt.event.*;
import view.*;

public class NavegacaoController {
    private final TelaPrincipal tela;

    public NavegacaoController(TelaPrincipal tela) {
        this.tela = tela;
        ActionListener inicio = e -> tela.mostrarCartao(TelaPrincipal.INICIO);
        ActionListener cadastro = e -> tela.mostrarCartao(TelaPrincipal.CADASTRO);
        ActionListener consulta = e -> tela.mostrarCartao(TelaPrincipal.CONSULTA);
        tela.getMenuInicio().addActionListener(inicio);
        tela.getMenuCadastro().addActionListener(cadastro);
        tela.getMenuConsulta().addActionListener(consulta);
        tela.getBotaoInicioCadastro().addActionListener(cadastro);
        tela.getBotaoInicioConsulta().addActionListener(consulta);
        ActionListener limpar = e -> tela.limparCampos();
        tela.getMenuLimpar().addActionListener(limpar);
        tela.getBotaoLimpar().addActionListener(limpar);
        tela.getMenuSair().addActionListener(e -> tela.solicitarFechamento());
    }
}
