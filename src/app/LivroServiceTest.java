package app;

import domain.*;
import dto.*;
import repository.*;
import service.*;

public class LivroServiceTest {
    public static void main(String[] args) {
        MemoriaLivroDAO dao = new MemoriaLivroDAO();
        LivroService service = new LivroService(dao);
        LivroEntradaDTO entrada = new LivroEntradaDTO(
            "Dom Casmurro", "Machado de Assis", "9788535910663", "Literatura"
        );
        int id = service.cadastrar(entrada);
        if (id <= 0 || service.listarTodos().size() != 1)
            throw new AssertionError("Falha no cadastro/listagem.");
        if (service.pesquisar("Literatura").size() != 1)
            throw new AssertionError("Falha na pesquisa.");
        LivroEntradaDTO atualizado = new LivroEntradaDTO(
            "Dom Casmurro - edição teste", "Machado de Assis",
            "9788535910663", "Literatura"
        );
        if (!service.atualizar("9788535910663", atualizado))
            throw new AssertionError("Falha na atualização.");
        if (!service.excluir("9788535910663") || !service.listarTodos().isEmpty())
            throw new AssertionError("Falha na exclusão.");
        System.out.println("TESTE APROVADO: serviço e DAO em memória.");
    }
}
