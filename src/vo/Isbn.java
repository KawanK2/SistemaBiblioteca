package vo;

import jakarta.persistence.*;
import java.util.*;

@Embeddable
public class Isbn {

    @Column(name = "isbn", nullable = false, unique = true, length = 20)
    private String valor;

    protected Isbn() {
        // Construtor exigido pelo Hibernate.
    }

    public Isbn(String valor) {
        if (valor == null) throw new IllegalArgumentException("O ISBN é obrigatório.");
        String normalizado = valor.replaceAll("[\\s-]", "").toUpperCase();
        if (!validar(normalizado)) {
            throw new IllegalArgumentException("ISBN inválido. Informe ISBN-10 ou ISBN-13.");
        }
        this.valor = normalizado;
    }

    private boolean validar(String isbn) {
        return isbn.matches("\\d{13}|\\d{9}[\\dX]");
    }

    public String getValor() { return valor; }

    @Override public String toString() { return valor; }
    @Override public boolean equals(Object o) {
        return o instanceof Isbn outro && Objects.equals(valor, outro.valor);
    }
    @Override public int hashCode() { return Objects.hash(valor); }
}
