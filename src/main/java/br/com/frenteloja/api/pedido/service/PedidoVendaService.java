package br.com.frenteloja.api.pedido.service;

import br.com.frenteloja.api.cliente.entity.Cliente;
import br.com.frenteloja.api.cliente.repository.ClienteRepository;
import br.com.frenteloja.api.pedido.config.PedidoVendaProperties;
import br.com.frenteloja.api.pedido.dto.PedidoVendaCreateRequest;
import br.com.frenteloja.api.pedido.dto.PedidoVendaResponse;
import br.com.frenteloja.api.pedido.dto.PedidoVendaUpdateRequest;
import br.com.frenteloja.api.pedido.entity.PedidoVenda;
import br.com.frenteloja.api.pedido.entity.PedidoVendaId;
import br.com.frenteloja.api.pedido.event.PedidoVendaEvent;
import br.com.frenteloja.api.pedido.mapper.PedidoVendaMapper;
import br.com.frenteloja.api.pedido.repository.PedidoVendaRepository;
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
 *
 * Diferença em relação ao ClienteService: a PK é composta, então os métodos públicos recebem as
 * 4 partes (empresa, filial, tipo, pedido) e montam o PedidoVendaId aqui dentro — o controller
 * fica com 4 @PathVariable e não precisa conhecer a classe de chave.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PedidoVendaService {

    private final PedidoVendaRepository repository;
    private final ClienteRepository clienteRepository;
    private final PedidoVendaMapper mapper;
    private final ApplicationEventPublisher eventos;
    private final PedidoVendaProperties properties;

    @Transactional(readOnly = true)
    public PaginaResponse<PedidoVendaResponse> listarPedidos(Pageable pageable) {
        log.debug("Listando pedidos: página {} tamanho {}", pageable.getPageNumber(), pageable.getPageSize());
        return PaginaResponse.de(repository.findAll(pageable).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public PedidoVendaResponse procurarPedido(Integer empresa, Integer filial, String tipo, Long pedido) {
        return mapper.toResponse(buscarOuFalhar(empresa, filial, tipo, pedido));
    }

    @Transactional
    public PedidoVendaResponse incluirPedido(PedidoVendaCreateRequest request) {
        PedidoVendaId chave = new PedidoVendaId(request.empresa(), request.filial(), request.tipo().trim(), request.pedido());
        // PK é informada por nós: sem esta checagem, o save() faria UPDATE em um pedido existente.
        if (repository.existsById(chave)) {
            throw new ConflitoException("Já existe pedido " + texto(chave));
        }
        // FK obrigatória: falha com 404 (e não com erro de banco) se o cliente não existir.
        Cliente cliente = buscarClienteOuFalhar(request.cliente());

        PedidoVenda salvo = repository.save(mapper.toEntity(request, cliente));
        log.info("Pedido {} incluído", texto(salvo));
        eventos.publishEvent(PedidoVendaEvent.de(PedidoVendaEvent.Tipo.CRIADO, salvo));
        return mapper.toResponse(salvo);
    }

    @Transactional
    public PedidoVendaResponse atualizarPedido(Integer empresa, Integer filial, String tipo, Long pedido,
                                               PedidoVendaUpdateRequest request) {
        PedidoVenda pv = buscarOuFalhar(empresa, filial, tipo, pedido);
        mapper.atualizar(pv, request);   // sem save(): entidade gerenciada -> UPDATE automático no commit
        log.info("Pedido {} atualizado", texto(pv));
        eventos.publishEvent(PedidoVendaEvent.de(PedidoVendaEvent.Tipo.ATUALIZADO, pv));
        return mapper.toResponse(pv);
    }

    @Transactional
    public void deletarPedido(Integer empresa, Integer filial, String tipo, Long pedido) {
        if (!properties.permitirExclusaoFisica()) {
            throw new OperacaoNaoPermitidaException(
                    "Exclusão física de pedidos está desabilitada neste ambiente (app.pedidos.permitir-exclusao-fisica).");
        }
        PedidoVenda pv = buscarOuFalhar(empresa, filial, tipo, pedido);
        repository.delete(pv);
        repository.flush();   // força o DELETE agora, para uma violação de FK aparecer aqui (-> 409)
        log.warn("Pedido {} EXCLUÍDO", texto(pv));
        eventos.publishEvent(PedidoVendaEvent.de(PedidoVendaEvent.Tipo.EXCLUIDO, pv));
    }

    private PedidoVenda buscarOuFalhar(Integer empresa, Integer filial, String tipo, Long pedido) {
        PedidoVendaId chave = new PedidoVendaId(empresa, filial, tipo.trim(), pedido);
        return repository.findById(chave)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado: " + texto(chave)));
    }

    private Cliente buscarClienteOuFalhar(String codigo) {
        return clienteRepository.findById(codigo.trim())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado: " + codigo));
    }

    private static String texto(PedidoVendaId chave) {
        return chave.getEmpresa() + "/" + chave.getFilial() + "/" + chave.getTipo() + "/" + chave.getPedido();
    }

    private static String texto(PedidoVenda pv) {
        return pv.getEmpresa() + "/" + pv.getFilial() + "/" + pv.getTipo() + "/" + pv.getPedido();
    }
}
