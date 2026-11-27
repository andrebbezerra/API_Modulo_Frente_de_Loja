package br.com.frenteloja.api.shared.exception;

/** Exceção de negócio; o GlobalExceptionHandler a converte em resposta HTTP. */
public class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}
