package app;

import controller.*;
import java.lang.reflect.*;
import java.util.*;

public class LivroControllerTest {
    public static void main(String[] args) {
        boolean possuiConstrutorComServico = Arrays.stream(LivroController.class.getConstructors())
            .map(Constructor::getParameterTypes)
            .anyMatch(tipos -> Arrays.stream(tipos).anyMatch(t -> t.getName().equals("service.LivroService")));
        if (!possuiConstrutorComServico)
            throw new AssertionError("Controlador não recebe o serviço por injeção.");
        for (Constructor<?> construtor : LivroController.class.getConstructors()) {
            for (Class<?> tipo : construtor.getParameterTypes()) {
                if (tipo.getName().startsWith("java.sql."))
                    throw new AssertionError("Controlador depende diretamente de JDBC.");
            }
        }
        System.out.println("TESTE APROVADO: controlador recebe serviço por construtor e não recebe tipos JDBC.");

    }
}
