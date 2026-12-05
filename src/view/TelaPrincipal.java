package view;

import java.awt.*;
import dto.*;
import java.util.*;

import java.awt.event.*;
import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.*;

public class TelaPrincipal extends JFrame {

    private CardLayout cardLayout;
    private JPanel painelCartoes;

    private JTextField campoTitulo;
    private JComboBox<String> campoAutor;
    private JButton botaoNovoAutor;
    private JTextField campoIsbn;
    private JComboBox<String> campoCategoria;

    private JButton botaoCadastrar;
    private JButton botaoLimpar;
    private JButton botaoInicioCadastro;
    private JButton botaoInicioConsulta;

    private JMenuItem menuInicio;
    private JMenuItem menuCadastro;
    private JMenuItem menuConsulta;
    private JMenuItem menuLimpar;
    private JMenuItem menuSair;

    public static final String INICIO = "INICIO";
    public static final String CADASTRO = "CADASTRO";
    public static final String CONSULTA = "CONSULTA";
    

	private JTable tabelaLivros;
	private LivroTableModel modeloTabela;
	private JTextField campoFiltro;
	private JButton botaoFiltrar;
	private JButton botaoLimparFiltro;
	private JButton botaoAtualizar;
	
	private JMenuItem menuSalvar;
	private JMenuItem menuPesquisar;
	private JButton botaoEditar;
	private JButton botaoExcluir;

	private String isbnOriginal;
	
	private boolean alteracoesPendentes = false;

    public TelaPrincipal() {

        setTitle("Sistema de Biblioteca");
        setSize(600, 450);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosing(WindowEvent e) {
                confirmarFechamento();
            }

            @Override
            public void windowClosed(WindowEvent e) {
                System.out.println("Recursos da janela liberados.");
            }
        });

        criarMenu();

        cardLayout = new CardLayout();
        painelCartoes = new JPanel(cardLayout);

        painelCartoes.add(criarPainelInicio(), INICIO);
        painelCartoes.add(criarPainelCadastro(), CADASTRO);
        painelCartoes.add(criarPainelConsulta(), CONSULTA);
        registrarAlteracoesPendentes();

        add(painelCartoes, BorderLayout.CENTER);

        mostrarCartao(INICIO);
    }

    private void criarMenu() {

        JMenuBar barraMenu = new JMenuBar();

        JMenu menuNavegacao = new JMenu("Navegação");

        menuInicio = new JMenuItem("Início");
        menuCadastro = new JMenuItem("Cadastro");
        menuConsulta = new JMenuItem("Consulta");

        menuInicio.setAccelerator(
            javax.swing.KeyStroke.getKeyStroke("control 1"));

        menuCadastro.setAccelerator(
            javax.swing.KeyStroke.getKeyStroke("control 2"));

        menuConsulta.setAccelerator(
            javax.swing.KeyStroke.getKeyStroke("control 3"));

        menuNavegacao.add(menuInicio);
        menuNavegacao.add(menuCadastro);
        menuNavegacao.add(menuConsulta);

        JMenu menuAcoes = new JMenu("Ações");

        menuSalvar = new JMenuItem("Salvar livro");
        menuPesquisar = new JMenuItem("Pesquisar livros");
        menuLimpar = new JMenuItem("Limpar cadastro");

        menuAcoes.add(menuSalvar);
        menuAcoes.add(menuPesquisar);
        menuAcoes.addSeparator();
        menuAcoes.add(menuLimpar);

        JMenu menuArquivo = new JMenu("Arquivo");

        menuSair = new JMenuItem("Sair");
        menuArquivo.add(menuSair);

        barraMenu.add(menuArquivo);
        barraMenu.add(menuNavegacao);
        barraMenu.add(menuAcoes);

        setJMenuBar(barraMenu);
    }

    private JPanel criarPainelInicio() {

        JPanel painel = new JPanel(new BorderLayout(10, 20));

        JLabel titulo = new JLabel(
            "Sistema de Biblioteca",
            SwingConstants.CENTER
        );

        titulo.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 24));

        JLabel mensagem = new JLabel(
            "Bem-vindo ao sistema de gerenciamento de livros!",
            SwingConstants.CENTER
        );

        JPanel botoes = new JPanel(new FlowLayout());

        botaoInicioCadastro = new JButton("Cadastrar Livro");
        botaoInicioConsulta = new JButton("Consultar Livros");

        botoes.add(botaoInicioCadastro);
        botoes.add(botaoInicioConsulta);

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(mensagem, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);

        return painel;
    }

    private JPanel criarPainelCadastro() {

        JPanel painel = new JPanel(new BorderLayout(15, 15));

        JLabel titulo = new JLabel(
            "Cadastro de Livros",
            SwingConstants.CENTER
        );

        titulo.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));

        JPanel formulario = new JPanel(new GridLayout(4, 2, 10, 15));

        campoTitulo = new JTextField();
        campoIsbn = new JTextField();

        campoCategoria = new JComboBox<>(new String[] {
            "Literatura",
            "Romance",
            "Tecnologia",
            "História",
            "Fantasia",
            "Educação"
        });
        
        campoAutor = new JComboBox<>();
        campoAutor.setEditable(false);

        botaoNovoAutor = new JButton("+");
        botaoNovoAutor.setToolTipText("Cadastrar novo autor");

        JPanel painelAutor = new JPanel(new BorderLayout(5, 0));

        painelAutor.add(campoAutor, BorderLayout.CENTER);
        painelAutor.add(botaoNovoAutor, BorderLayout.EAST);

        formulario.add(new JLabel("Título:"));
        formulario.add(campoTitulo);
        
        formulario.add(new JLabel("Autor:"));
        formulario.add(painelAutor);

        formulario.add(new JLabel("ISBN:"));
        formulario.add(campoIsbn);

        formulario.add(new JLabel("Categoria:"));
        formulario.add(campoCategoria);

        JPanel botoes = new JPanel(new FlowLayout());

        botaoCadastrar = new JButton("Cadastrar");
        botaoLimpar = new JButton("Limpar");

        botoes.add(botaoCadastrar);
        botoes.add(botaoLimpar);

        botaoLimpar.addActionListener(e -> limparCampos());

        painel.add(titulo, BorderLayout.NORTH);
        painel.add(formulario, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);

        return painel;
    }



	private JPanel criarPainelConsulta() {
	
	    JPanel painel = new JPanel(new BorderLayout(10, 10));
	
	    JLabel titulo = new JLabel(
	        "Consulta de Livros",
	        SwingConstants.CENTER
	    );
	
	    titulo.setFont(new Font("Arial", Font.BOLD, 20));
	
	    modeloTabela = new LivroTableModel(
	        new java.util.ArrayList<>()
	    );
	
	    tabelaLivros = new JTable(modeloTabela);
	
	    tabelaLivros.setSelectionMode(
	        ListSelectionModel.SINGLE_SELECTION
	    );
	
	    tabelaLivros.setRowHeight(25);
	    tabelaLivros.setAutoCreateRowSorter(true);
	
	    tabelaLivros.getColumnModel().getColumn(0).setPreferredWidth(180);
	    tabelaLivros.getColumnModel().getColumn(1).setPreferredWidth(130);
	    tabelaLivros.getColumnModel().getColumn(2).setPreferredWidth(130);
	    tabelaLivros.getColumnModel().getColumn(3).setPreferredWidth(120);
	
	    JScrollPane rolagem = new JScrollPane(tabelaLivros);
	
	    // Painel de pesquisa
	    JPanel filtro = new JPanel(new FlowLayout());
	
	    campoFiltro = new JTextField(15);
	    botaoFiltrar = new JButton("Pesquisar");
	    botaoLimparFiltro = new JButton("Limpar filtro");
	    botaoAtualizar = new JButton("Atualizar");
	
	    filtro.add(new JLabel("Pesquisar título:"));
	    filtro.add(campoFiltro);
	    filtro.add(botaoFiltrar);
	    filtro.add(botaoLimparFiltro);
	    filtro.add(botaoAtualizar);
	
	    // Painel de ações da tabela
	    JPanel acoesTabela = new JPanel(new FlowLayout());
	
	    botaoEditar = new JButton("Editar selecionado");
	    botaoExcluir = new JButton("Excluir selecionado");
	
	    acoesTabela.add(botaoEditar);
	    acoesTabela.add(botaoExcluir);
	
	    // Agrupa pesquisa e ações em linhas separadas
	    JPanel painelInferior = new JPanel(new BorderLayout());
	
	    painelInferior.add(filtro, BorderLayout.NORTH);
	    painelInferior.add(acoesTabela, BorderLayout.SOUTH);
	
	    painel.add(titulo, BorderLayout.NORTH);
	    painel.add(rolagem, BorderLayout.CENTER);
	    painel.add(painelInferior, BorderLayout.SOUTH);
	
	    return painel;
	}



    public void mostrarCartao(String nome) {
        cardLayout.show(painelCartoes, nome);
    }

    public String getTituloInformado() {
        return campoTitulo.getText();
    }
    
    public JButton getBotaoNovoAutor() {
        return botaoNovoAutor;
    }

    public String getAutorSelecionado() {
        Object selecionado = campoAutor.getSelectedItem();

        return selecionado == null
            ? null
            : selecionado.toString();
    }

    public void atualizarAutores(java.util.List<domain.Autor> autores) {

        campoAutor.removeAllItems();

        for (domain.Autor autor : autores) {
            campoAutor.addItem(autor.getNome());
        }
    }

    public void selecionarAutor(String nome) {
        campoAutor.setSelectedItem(nome);
    }

    public String getIsbnInformado() {
        return campoIsbn.getText();
    }

    public String getCategoriaSelecionada() {
        return (String) campoCategoria.getSelectedItem();
    }

    public void setAcaoCadastrar(ActionListener acao) {
        botaoCadastrar.addActionListener(acao);
    }

    public void mostrarMensagem(String mensagem, int tipo) {
        javax.swing.JOptionPane.showMessageDialog(
            this, mensagem, "Sistema de Biblioteca", tipo
        );
    }

    public void limparCampos() {

        campoTitulo.setText("");
        campoAutor.setSelectedIndex(-1);
        campoIsbn.setText("");
        campoCategoria.setSelectedIndex(0);

        alteracoesPendentes = false;
    }

    public JButton getBotaoInicioCadastro() {
        return botaoInicioCadastro;
    }

    public JButton getBotaoInicioConsulta() {
        return botaoInicioConsulta;
    }

    public JButton getBotaoLimpar() {
        return botaoLimpar;
    }

    public JMenuItem getMenuInicio() {
        return menuInicio;
    }

    public JMenuItem getMenuCadastro() {
        return menuCadastro;
    }

    public JMenuItem getMenuConsulta() {
        return menuConsulta;
    }

    public JMenuItem getMenuLimpar() {
        return menuLimpar;
    }

    public JMenuItem getMenuSair() {
        return menuSair;
    }

	public void atualizarTabela(java.util.List<LivroSaidaDTO> livros) {
	    modeloTabela.atualizarDados(livros);
	}
	
	public void aplicarFiltro(String texto) {
	
	    TableRowSorter<LivroTableModel> ordenador =
	        new TableRowSorter<>(modeloTabela);
	
	    tabelaLivros.setRowSorter(ordenador);
	
	    if (texto == null || texto.trim().isEmpty()) {
	        ordenador.setRowFilter(null);
	    } else {
	        ordenador.setRowFilter(
	            RowFilter.regexFilter(
	                "(?i)" + java.util.regex.Pattern.quote(texto), 0
	            )
	        );
	    }
	}
	
	public void limparFiltro() {
	    campoFiltro.setText("");
	    aplicarFiltro("");
	}
	
	public void configurarAcoesFiltro(ActionListener filtrar,
	                                  ActionListener limpar,
	                                  ActionListener atualizar) {
	
	    botaoFiltrar.addActionListener(filtrar);
	    botaoLimparFiltro.addActionListener(limpar);
	    botaoAtualizar.addActionListener(atualizar);
	}
	public String getTextoFiltro() {
	    return campoFiltro.getText();
	}
	public JMenuItem getMenuSalvar() {
	    return menuSalvar;
	}

	public JMenuItem getMenuPesquisar() {
	    return menuPesquisar;
	}
	private void registrarAlteracoesPendentes() {

	    DocumentListener listener = new DocumentListener() {

	        @Override
	        public void insertUpdate(DocumentEvent e) {
	            alteracoesPendentes = true;
	        }

	        @Override
	        public void removeUpdate(DocumentEvent e) {
	            alteracoesPendentes = true;
	        }

	        @Override
	        public void changedUpdate(DocumentEvent e) {
	            alteracoesPendentes = true;
	        }
	    };

	    campoTitulo.getDocument().addDocumentListener(listener);
	    campoAutor.addActionListener(e -> {
	        alteracoesPendentes = true;
	    });
	    campoIsbn.getDocument().addDocumentListener(listener);
	}
	private void confirmarFechamento() {

	    if (alteracoesPendentes) {

	        int resposta = JOptionPane.showConfirmDialog(
	            this,
	            "Existem alterações não salvas. Deseja realmente sair?",
	            "Confirmar saída",
	            JOptionPane.YES_NO_OPTION,
	            JOptionPane.WARNING_MESSAGE
	        );

	        if (resposta != JOptionPane.YES_OPTION) {
	            return;
	        }
	    }

	    dispose();
	    System.exit(0);
	}	
	public void marcarComoSalvo() {
	    alteracoesPendentes = false;
	}
	public void solicitarFechamento() {
	    confirmarFechamento();
	}
	public void setPesquisaEmAndamento(boolean andamento) {

	    botaoFiltrar.setEnabled(!andamento);
	    menuPesquisar.setEnabled(!andamento);
	    botaoAtualizar.setEnabled(!andamento);
	}
	public JButton getBotaoEditar() {
	    return botaoEditar;
	}

	public JButton getBotaoExcluir() {
	    return botaoExcluir;
	}
	public LivroSaidaDTO getLivroSelecionado() {

	    int linha = tabelaLivros.getSelectedRow();

	    if (linha == -1) {
	        return null;
	    }

	    int linhaModelo = tabelaLivros.convertRowIndexToModel(linha);

	    return modeloTabela.getLivro(linhaModelo);
	}
	public void prepararEdicao(LivroSaidaDTO livro) {

	    if (livro == null) {
	        return;
	    }

	    campoTitulo.setText(livro.getTitulo());
	    campoAutor.setSelectedItem(livro.getAutor());
	    campoIsbn.setText(livro.getIsbn());
	    campoCategoria.setSelectedItem(
	        livro.getCategoria()
	    );

	    isbnOriginal = livro.getIsbn();

	    botaoCadastrar.setText("Salvar alterações");

	    mostrarCartao(CADASTRO);
	}
	public String getIsbnOriginal() {
	    return isbnOriginal;
	}

	public void finalizarEdicao() {
	    isbnOriginal = null;
	    botaoCadastrar.setText("Cadastrar");
	    marcarComoSalvo();
	}
}

