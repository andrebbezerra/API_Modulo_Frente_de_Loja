package br.com.frenteloja.api.shared.exception;

/** Exceção de negócio; o GlobalExceptionHandler a converte em resposta HTTP. */
public class OperacaoNaoPermitidaException extends RuntimeException {
    public OperacaoNaoPermitidaException(String mensagem) {
        super(mensagem);
    }
}
