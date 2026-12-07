package br.com.frenteloja.api.pedido.controller;

import br.com.frenteloja.api.pedido.dto.ItemPedidoVendaCreateRequest;
import br.com.frenteloja.api.pedido.dto.ItemPedidoVendaResponse;
import br.com.frenteloja.api.pedido.dto.ItemPedidoVendaUpdateRequest;
import br.com.frenteloja.api.pedido.service.ItemPedidoVendaService;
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

@RestController
@RequestMapping("/api/v1/itens-pedido-venda")
@RequiredArgsConstructor
@Tag(name = "Itens de pedido", description = "CRUD de itens de pedido de venda (tabela public.esiteven)")
public class ItemPedidoVendaController {

    private final ItemPedidoVendaService service;

    @GetMapping
    @Operation(summary = "Lista itens com paginação")
    public PaginaResponse<ItemPedidoVendaResponse> listarItens(
            @ParameterObject @PageableDefault(size = 50, sort = {"empresa", "filial", "tipo", "pedido", "item"})
            Pageable pageable) {
        return service.listarItens(pageable);
    }

    @GetMapping("/{empresa}/{filial}/{tipo}/{pedido}/{item}")
    @Operation(summary = "Procura item pela chave composta")
    public ItemPedidoVendaResponse procurarItem(@PathVariable("empresa") Integer empresa,
                                                @PathVariable("filial") Integer filial,
                                                @PathVariable("tipo") String tipo,
                                                @PathVariable("pedido") Long pedido,
                                                @PathVariable("item") Integer item) {
        return service.procurarItem(empresa, filial, tipo, pedido, item);
    }

    @PostMapping
    @Operation(summary = "Inclui um item em um pedido existente")
    public ResponseEntity<ItemPedidoVendaResponse> incluirItem(@Valid @RequestBody ItemPedidoVendaCreateRequest request) {
        ItemPedidoVendaResponse criado = service.incluirItem(request);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{empresa}/{filial}/{tipo}/{pedido}/{item}")
                .buildAndExpand(criado.empresa(), criado.filial(), criado.tipo(), criado.pedido(), criado.item())
                .toUri();
        return ResponseEntity.created(local).body(criado);
    }

    @PutMapping("/{empresa}/{filial}/{tipo}/{pedido}/{item}")
    @Operation(summary = "Atualiza os dados de um item")
    public ItemPedidoVendaResponse atualizarItem(@PathVariable("empresa") Integer empresa,
                                                 @PathVariable("filial") Integer filial,
                                                 @PathVariable("tipo") String tipo,
                                                 @PathVariable("pedido") Long pedido,
                                                 @PathVariable("item") Integer item,
                                                 @Valid @RequestBody ItemPedidoVendaUpdateRequest request) {
        return service.atualizarItem(empresa, filial, tipo, pedido, item, request);
    }

    @DeleteMapping("/{empresa}/{filial}/{tipo}/{pedido}/{item}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um item (somente ADMIN e se a exclusão física estiver habilitada)")
    public void deletarItem(@PathVariable("empresa") Integer empresa, @PathVariable("filial") Integer filial,
                            @PathVariable("tipo") String tipo, @PathVariable("pedido") Long pedido,
                            @PathVariable("item") Integer item) {
        service.deletarItem(empresa, filial, tipo, pedido, item);
    }
}