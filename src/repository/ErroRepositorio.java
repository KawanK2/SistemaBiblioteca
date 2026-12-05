package repository;

public class ErroRepositorio extends RuntimeException {
    public ErroRepositorio(String mensagem, Throwable causa) { super(mensagem, causa); }
    public ErroRepositorio(String mensagem) { super(mensagem); }
}
