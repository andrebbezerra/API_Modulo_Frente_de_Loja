package br.com.frenteloja.api.shared.web;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Envelope de paginação próprio e estável. Evitamos serializar o PageImpl do Spring Data
 * diretamente porque o formato JSON dele não é um contrato garantido entre versões.
 * Reutilize para pedidos, itens, produtos...
 */
public record PaginaResponse<T>(
        List<T> conteudo,
        int pagina,
        int tamanho,
        long totalElementos,
        int totalPaginas,
        boolean primeira,
        boolean ultima
) {
    public static <T> PaginaResponse<T> de(Page<T> page) {
        return new PaginaResponse<>(
                page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages(), page.isFirst(), page.isLast());
    }
}
