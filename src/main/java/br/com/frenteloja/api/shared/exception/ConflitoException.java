package br.com.frenteloja.api.shared.exception;

/** Exceção de negócio; o GlobalExceptionHandler a converte em resposta HTTP. */
public class ConflitoException extends RuntimeException {
    public ConflitoException(String mensagem) {
        super(mensagem);
    }
}
