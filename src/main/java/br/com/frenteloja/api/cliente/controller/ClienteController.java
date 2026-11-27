package br.com.frenteloja.api.cliente.controller;

import br.com.frenteloja.api.cliente.dto.ClienteCreateRequest;
import br.com.frenteloja.api.cliente.dto.ClienteResponse;
import br.com.frenteloja.api.cliente.dto.ClienteUpdateRequest;
import br.com.frenteloja.api.cliente.service.ClienteService;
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
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

/**
 * Camada WEB: só traduz HTTP <-> chamadas ao service. Sem regra de negócio aqui.
 * "/api/v1" no caminho = versionamento da API: uma v2 futura convive com a v1.
 */
@RestController
@RequestMapping("/api/v1/clientes")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "CRUD de clientes (tabela public.crcli)")
public class ClienteController {

    private final ClienteService service;

    @GetMapping
    @Operation(summary = "Lista clientes com paginação (padrão 50 por página)",
            description = "Parâmetros: page (começa em 0), size (máx. 100) e sort (ex.: sort=nomeCliente,asc).")
    public PaginaResponse<ClienteResponse> listarClientes(
            @ParameterObject @PageableDefault(size = 50, sort = "codCliente") Pageable pageable) {
        return service.listarClientes(pageable);
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Procura cliente pelo código")
    public ClienteResponse procurarPorCodigo(@PathVariable String codigo) {
        return service.procurarPorCodigo(codigo);
    }

    @PostMapping
    @Operation(summary = "Inclui um cliente")
    public ResponseEntity<ClienteResponse> incluirCliente(@Valid @RequestBody ClienteCreateRequest request) {
        ClienteResponse criado = service.incluirCliente(request);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{codigo}").buildAndExpand(criado.codCliente()).toUri();
        return ResponseEntity.created(local).body(criado);   // 201 + header Location
    }

    @PutMapping("/{codigo}")
    @Operation(summary = "Atualiza um cliente")
    public ClienteResponse atualizarCliente(@PathVariable String codigo,
                                            @Valid @RequestBody ClienteUpdateRequest request) {
        return service.atualizarCliente(codigo, request);
    }

    @DeleteMapping("/{codigo}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um cliente (somente ADMIN e se a exclusão física estiver habilitada)")
    public void deletarCliente(@PathVariable String codigo) {
        service.deletarCliente(codigo);
    }
}
