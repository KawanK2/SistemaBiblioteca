package controller;

import domain.*;
import javax.swing.*;
import repository.*;

public class AutorController {
    private final AutorRepository repositorio;

    public AutorController(AutorRepository repositorio) {
        this.repositorio = repositorio;
    }

    public boolean cadastrar(String nome) {
        try {
            if (nome == null || nome.trim().isEmpty()) {
                JOptionPane.showMessageDialog(null, "Informe o nome do autor.",
                    "Validação", JOptionPane.WARNING_MESSAGE);
                return false;
            }
            boolean ok = repositorio.inserir(new Autor(nome));
            if (ok) JOptionPane.showMessageDialog(null, "Autor cadastrado com sucesso!",
                "Cadastro de autor", JOptionPane.INFORMATION_MESSAGE);
            return ok;
        } catch (RuntimeException e) {
            String mensagem = "AUTOR_DUPLICADO".equals(e.getMessage())
                ? "Esse autor já está cadastrado." : "Não foi possível cadastrar o autor.";
            JOptionPane.showMessageDialog(null, mensagem, "Cadastro de autor",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
    }
}
