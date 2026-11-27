package br.com.frenteloja.api.cliente.service;

import br.com.frenteloja.api.cliente.config.ClienteProperties;
import br.com.frenteloja.api.cliente.dto.ClienteCreateRequest;
import br.com.frenteloja.api.cliente.dto.ClienteResponse;
import br.com.frenteloja.api.cliente.dto.ClienteUpdateRequest;
import br.com.frenteloja.api.cliente.entity.Cliente;
import br.com.frenteloja.api.cliente.event.ClienteEvent;
import br.com.frenteloja.api.cliente.mapper.ClienteMapper;
import br.com.frenteloja.api.cliente.repository.ClienteRepository;
import br.com.frenteloja.api.shared.exception.ConflitoException;
import br.com.frenteloja.api.shared.exception.OperacaoNaoPermitidaException;
import br.com.frenteloja.api.shared.exception.RecursoNaoEncontradoException;
import br.com.frenteloja.api.shared.web.PaginaResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Camada de NEGÓCIO: regras, transações e orquestração. O controller não conhece o banco
 * e o repository não conhece HTTP; tudo que é "regra" mora aqui.
 *
 * @Transactional: cada método roda em uma transação (commit no fim, rollback se lançar exceção).
 * readOnly = true nas consultas permite otimizações do Hibernate/driver.
 * @RequiredArgsConstructor (Lombok) gera o construtor com os campos final -> injeção de dependência
 * por construtor, a forma recomendada (facilita testes).
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ClienteService {

    private final ClienteRepository repository;
    private final ClienteMapper mapper;
    private final ApplicationEventPublisher eventos;
    private final ClienteProperties properties;

    @Transactional(readOnly = true)
    public PaginaResponse<ClienteResponse> listarClientes(Pageable pageable) {
        log.debug("Listando clientes: página {} tamanho {}", pageable.getPageNumber(), pageable.getPageSize());
        return PaginaResponse.de(repository.findAll(pageable).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ClienteResponse procurarPorCodigo(String codigo) {
        return mapper.toResponse(buscarOuFalhar(codigo));
    }

    @Transactional
    public ClienteResponse incluirCliente(ClienteCreateRequest request) {
        String codigo = request.codCliente().trim();
        // PK é informada por nós: sem esta checagem, o save() faria UPDATE em um cliente existente.
        if (repository.existsById(codigo)) {
            throw new ConflitoException("Já existe cliente com o código " + codigo);
        }
        Cliente salvo = repository.save(mapper.toEntity(request));
        log.info("Cliente {} incluído", salvo.getCodCliente());
        eventos.publishEvent(ClienteEvent.de(ClienteEvent.Tipo.CRIADO, salvo.getCodCliente(), salvo.getNomeCliente()));
        return mapper.toResponse(salvo);
    }

    @Transactional
    public ClienteResponse atualizarCliente(String codigo, ClienteUpdateRequest request) {
        Cliente cliente = buscarOuFalhar(codigo);
        mapper.atualizar(cliente, request);   // sem save(): entidade gerenciada -> UPDATE automático no commit
        log.info("Cliente {} atualizado", codigo);
        eventos.publishEvent(ClienteEvent.de(ClienteEvent.Tipo.ATUALIZADO, codigo, cliente.getNomeCliente()));
        return mapper.toResponse(cliente);
    }

    @Transactional
    public void deletarCliente(String codigo) {
        if (!properties.permitirExclusaoFisica()) {
            throw new OperacaoNaoPermitidaException(
                    "Exclusão física de clientes está desabilitada neste ambiente (app.clientes.permitir-exclusao-fisica).");
        }
        Cliente cliente = buscarOuFalhar(codigo);
        repository.delete(cliente);
        repository.flush();   // força o DELETE agora, para uma violação de FK aparecer aqui (-> 409)
        log.warn("Cliente {} EXCLUÍDO", codigo);
        eventos.publishEvent(ClienteEvent.de(ClienteEvent.Tipo.EXCLUIDO, codigo, cliente.getNomeCliente()));
    }

    private Cliente buscarOuFalhar(String codigo) {
        return repository.findById(codigo.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + codigo));
    }
}
