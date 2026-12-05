package service;

public class LivroServiceException extends RuntimeException {
    public LivroServiceException(String mensagem) { super(mensagem); }
    public LivroServiceException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
