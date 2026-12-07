package br.com.frenteloja.api.pedido.controller;

import br.com.frenteloja.api.pedido.dto.PedidoVendaCreateRequest;
import br.com.frenteloja.api.pedido.dto.PedidoVendaResponse;
import br.com.frenteloja.api.pedido.dto.PedidoVendaUpdateRequest;
import br.com.frenteloja.api.pedido.service.PedidoVendaService;
import br.com.frenteloja.api.shared.web.PaginaResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Camada WEB: só traduz HTTP <-> chamadas ao service. Sem regra de negócio aqui.
 * "/api/v1" no caminho = versionamento da API: uma v2 futura convive com a v1.
 *
 * Diferença em relação ao ClienteController: a PK é composta, então o "código" virou
 * quatro @PathVariable (empresa/filial/tipo/pedido) em todos os endpoints de item.
 */
@RestController
@RequestMapping("/api/v1/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "CRUD de pedidos de venda (tabela public.espedven)")
public class PedidoVendaController {

    private final PedidoVendaService service;

    @GetMapping
    @Operation(summary = "Lista pedidos com paginação (padrão 50 por página)",
            description = "Parâmetros: page (começa em 0), size (máx. 100) e sort (ex.: sort=pedido,desc).")
    public PaginaResponse<PedidoVendaResponse> listarPedidos(
            @ParameterObject @PageableDefault(size = 50, sort = {"empresa", "filial", "tipo", "pedido"}) Pageable pageable) {
        return service.listarPedidos(pageable);
    }

    @GetMapping("/{empresa}/{filial}/{tipo}/{pedido}")
    @Operation(summary = "Procura pedido pela chave composta (empresa/filial/tipo/pedido)")
    public PedidoVendaResponse procurarPedido(@PathVariable("empresa") Integer empresa,
                                              @PathVariable("filial") Integer filial,
                                              @PathVariable("tipo") String tipo,
                                              @PathVariable("pedido") Long pedido) {
        return service.procurarPedido(empresa, filial, tipo, pedido);
    }

    @PostMapping
    @Operation(summary = "Inclui um pedido")
    public ResponseEntity<PedidoVendaResponse> incluirPedido(@Valid @RequestBody PedidoVendaCreateRequest request) {
        PedidoVendaResponse criado = service.incluirPedido(request);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{empresa}/{filial}/{tipo}/{pedido}")
                .buildAndExpand(criado.empresa(), criado.filial(), criado.tipo(), criado.pedido())
                .toUri();
        return ResponseEntity.created(local).body(criado);   // 201 + header Location
    }

    @PutMapping("/{empresa}/{filial}/{tipo}/{pedido}")
    @Operation(summary = "Atualiza um pedido")
    public PedidoVendaResponse atualizarPedido(@PathVariable("empresa") Integer empresa,
                                               @PathVariable("filial") Integer filial,
                                               @PathVariable("tipo") String tipo,
                                               @PathVariable("pedido") Long pedido,
                                               @Valid @RequestBody PedidoVendaUpdateRequest request) {
        return service.atualizarPedido(empresa, filial, tipo, pedido, request);
    }

    @DeleteMapping("/{empresa}/{filial}/{tipo}/{pedido}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um pedido (somente ADMIN e se a exclusão física estiver habilitada)")
    public void deletarPedido(@PathVariable("empresa") Integer empresa,
                              @PathVariable("filial") Integer filial,
                              @PathVariable("tipo") String tipo,
                              @PathVariable("pedido") Long pedido) {
        service.deletarPedido(empresa, filial, tipo, pedido);
    }
}
