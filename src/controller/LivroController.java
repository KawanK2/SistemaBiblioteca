package controller;

import domain.*;
import dto.*;
import java.awt.event.*;
import java.util.*;
import java.util.concurrent.*;
import javax.swing.*;
import repository.*;
import service.*;
import view.*;

public class LivroController {
    private final TelaPrincipal tela;
    private final LivroService servico;
    private final AutorRepository repositorioAutores;
    private final AutorController autorController;

    public LivroController(TelaPrincipal tela, LivroService servico,
                           AutorRepository repositorioAutores,
                           AutorController autorController) {
        this.tela = tela;
        this.servico = servico;
        this.repositorioAutores = repositorioAutores;
        this.autorController = autorController;

        carregarAutores(null);
        tela.getBotaoNovoAutor().addActionListener(e -> abrirCadastroAutor());

        ActionListener salvar = e -> salvarLivro();
        tela.setAcaoCadastrar(salvar);
        tela.getMenuSalvar().addActionListener(salvar);

        ActionListener pesquisar = e -> pesquisarLivros();
        tela.configurarAcoesFiltro(pesquisar, e -> tela.limparFiltro(), e -> atualizarTabela());
        tela.getMenuPesquisar().addActionListener(pesquisar);
        tela.getBotaoEditar().addActionListener(e -> editarSelecionado());
        tela.getBotaoExcluir().addActionListener(e -> excluirSelecionado());

        atualizarTabela();
    }

    private void salvarLivro() {
        try {
            LivroEntradaDTO entrada = new LivroEntradaDTO(
                tela.getTituloInformado(),
                tela.getAutorSelecionado(),
                tela.getIsbnInformado(),
                tela.getCategoriaSelecionada()
            );
            String isbnOriginal = tela.getIsbnOriginal();
            if (isbnOriginal == null) {
                int id = servico.cadastrar(entrada);
                tela.mostrarMensagem("Livro cadastrado com sucesso! ID: " + id,
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                if (!servico.atualizar(isbnOriginal, entrada)) {
                    tela.mostrarMensagem("Livro não encontrado para atualização.",
                        JOptionPane.WARNING_MESSAGE);
                    return;
                }
                tela.mostrarMensagem("Livro atualizado com sucesso!",
                    JOptionPane.INFORMATION_MESSAGE);
            }
            tela.finalizarEdicao();
            tela.limparCampos();
            atualizarTabela();
        } catch (LivroServiceException | IllegalArgumentException e) {
            tela.mostrarMensagem(e.getMessage(), JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            tela.mostrarMensagem("Não foi possível salvar o livro: " + e.getMessage(),
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void atualizarTabela() {
        try { tela.atualizarTabela(servico.listarTodos()); }
        catch (RuntimeException e) {
            tela.mostrarMensagem("Não foi possível carregar os livros.", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void pesquisarLivros() {
        String filtro = tela.getTextoFiltro();
        tela.setPesquisaEmAndamento(true);
        SwingWorker<List<LivroSaidaDTO>, Void> tarefa = new SwingWorker<>() {
            @Override protected List<LivroSaidaDTO> doInBackground() {
                return servico.pesquisar(filtro);
            }
            @Override protected void done() {
                try {
                    List<LivroSaidaDTO> livros = get();
                    tela.atualizarTabela(livros);
                    if (livros.isEmpty()) tela.mostrarMensagem("Nenhum livro encontrado.", JOptionPane.INFORMATION_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    tela.mostrarMensagem("A pesquisa foi interrompida.", JOptionPane.ERROR_MESSAGE);
                } catch (ExecutionException e) {
                    tela.mostrarMensagem("Não foi possível consultar os livros.", JOptionPane.ERROR_MESSAGE);
                } finally { tela.setPesquisaEmAndamento(false); }
            }
        };
        tarefa.execute();
    }

    private void editarSelecionado() {
        LivroSaidaDTO livro = tela.getLivroSelecionado();
        if (livro == null) {
            tela.mostrarMensagem("Selecione um livro na tabela.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        tela.prepararEdicao(livro);
    }

    private void excluirSelecionado() {
        LivroSaidaDTO livro = tela.getLivroSelecionado();
        if (livro == null) {
            tela.mostrarMensagem("Selecione um livro para excluir.", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int resposta = JOptionPane.showConfirmDialog(tela,
            "Deseja realmente excluir o livro \"" + livro.getTitulo() + "\"?",
            "Confirmar exclusão", JOptionPane.YES_NO_OPTION);
        if (resposta != JOptionPane.YES_OPTION) return;
        try {
            if (servico.excluir(livro.getIsbn())) {
                tela.mostrarMensagem("Livro excluído com sucesso!", JOptionPane.INFORMATION_MESSAGE);
                pesquisarLivros();
            } else {
                tela.mostrarMensagem("O livro não foi encontrado.", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RuntimeException e) {
            tela.mostrarMensagem("Não foi possível excluir o livro.", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void carregarAutores(String selecionado) {
        try {
            List<Autor> autores = repositorioAutores.listarTodos();
            tela.atualizarAutores(autores);
            if (selecionado != null) tela.selecionarAutor(selecionado);
        } catch (RuntimeException e) {
            tela.mostrarMensagem("Não foi possível carregar os autores.", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirCadastroAutor() {
        DialogoAutor dialogo = new DialogoAutor(tela);
        dialogo.getBotaoSalvar().addActionListener(e -> {
            if (autorController.cadastrar(dialogo.getNomeAutor())) {
                String nome = dialogo.getNomeAutor();
                dialogo.dispose();
                carregarAutores(nome);
            }
        });
        dialogo.setVisible(true);
    }
}
