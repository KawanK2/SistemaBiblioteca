package view;

import dto.*;
import java.util.*;
import javax.swing.table.*;

public class LivroTableModel extends AbstractTableModel {
    private final String[] colunas = {"Título", "Autor", "ISBN", "Categoria"};
    private List<LivroSaidaDTO> livros;

    public LivroTableModel(List<LivroSaidaDTO> livros) { this.livros = livros; }
    @Override public int getRowCount() { return livros.size(); }
    @Override public int getColumnCount() { return colunas.length; }
    @Override public String getColumnName(int coluna) { return colunas[coluna]; }
    @Override public Class<?> getColumnClass(int coluna) { return String.class; }

    @Override public Object getValueAt(int linha, int coluna) {
        LivroSaidaDTO livro = livros.get(linha);
        return switch (coluna) {
            case 0 -> livro.getTitulo();
            case 1 -> livro.getAutor();
            case 2 -> livro.getIsbn();
            case 3 -> livro.getCategoria();
            default -> null;
        };
    }

    @Override public boolean isCellEditable(int linha, int coluna) { return false; }
    public void atualizarDados(List<LivroSaidaDTO> novosLivros) {
        livros = List.copyOf(novosLivros);
        fireTableDataChanged();
    }
    public LivroSaidaDTO getLivro(int linha) { return livros.get(linha); }
}
