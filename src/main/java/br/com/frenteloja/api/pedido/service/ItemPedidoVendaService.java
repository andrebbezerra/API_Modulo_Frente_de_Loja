package br.com.frenteloja.api.pedido.service;

import br.com.frenteloja.api.pedido.config.PedidoVendaProperties;
import br.com.frenteloja.api.pedido.dto.ItemPedidoVendaCreateRequest;
import br.com.frenteloja.api.pedido.dto.ItemPedidoVendaResponse;
import br.com.frenteloja.api.pedido.dto.ItemPedidoVendaUpdateRequest;
import br.com.frenteloja.api.pedido.entity.ItemPedidoVenda;
import br.com.frenteloja.api.pedido.entity.ItemPedidoVendaId;
import br.com.frenteloja.api.pedido.entity.PedidoVenda;
import br.com.frenteloja.api.pedido.entity.PedidoVendaId;
import br.com.frenteloja.api.pedido.event.ItemPedidoVendaEvent;
import br.com.frenteloja.api.pedido.mapper.ItemPedidoVendaMapper;
import br.com.frenteloja.api.pedido.repository.ItemPedidoVendaRepository;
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

@Service
@RequiredArgsConstructor
@Slf4j
public class ItemPedidoVendaService {

    private final ItemPedidoVendaRepository repository;
    private final PedidoVendaRepository pedidoRepository;
    private final ItemPedidoVendaMapper mapper;
    private final ApplicationEventPublisher eventos;
    private final PedidoVendaProperties properties;

    @Transactional(readOnly = true)
    public PaginaResponse<ItemPedidoVendaResponse> listarItens(Pageable pageable) {
        log.debug("Listando itens: página {} tamanho {}", pageable.getPageNumber(), pageable.getPageSize());
        return PaginaResponse.de(repository.findAll(pageable).map(mapper::toResponse));
    }

    @Transactional(readOnly = true)
    public ItemPedidoVendaResponse procurarItem(Integer empresa, Integer filial, String tipo, Long pedido, Integer item) {
        return mapper.toResponse(buscarOuFalhar(empresa, filial, tipo, pedido, item));
    }

    @Transactional
    public ItemPedidoVendaResponse incluirItem(ItemPedidoVendaCreateRequest request) {
        ItemPedidoVendaId chave = chave(request.empresa(), request.filial(), request.tipo(), request.pedido(), request.item());
        if (repository.existsById(chave)) {
            throw new ConflitoException("Já existe item " + texto(chave));
        }
        PedidoVenda pedido = buscarPedidoOuFalhar(chave);
        ItemPedidoVenda salvo = repository.save(mapper.toEntity(request, pedido));
        log.info("Item {} incluído", texto(salvo));
        eventos.publishEvent(ItemPedidoVendaEvent.de(ItemPedidoVendaEvent.Tipo.CRIADO, salvo));
        return mapper.toResponse(salvo);
    }

    @Transactional
    public ItemPedidoVendaResponse atualizarItem(Integer empresa, Integer filial, String tipo, Long pedido, Integer item,
                                                 ItemPedidoVendaUpdateRequest request) {
        ItemPedidoVenda entidade = buscarOuFalhar(empresa, filial, tipo, pedido, item);
        mapper.atualizar(entidade, request);
        log.info("Item {} atualizado", texto(entidade));
        eventos.publishEvent(ItemPedidoVendaEvent.de(ItemPedidoVendaEvent.Tipo.ATUALIZADO, entidade));
        return mapper.toResponse(entidade);
    }

    @Transactional
    public void deletarItem(Integer empresa, Integer filial, String tipo, Long pedido, Integer item) {
        if (!properties.permitirExclusaoFisica()) {
            throw new OperacaoNaoPermitidaException(
                    "Exclusão física de itens está desabilitada neste ambiente (app.pedidos.permitir-exclusao-fisica).");
        }
        ItemPedidoVenda entidade = buscarOuFalhar(empresa, filial, tipo, pedido, item);
        repository.delete(entidade);
        repository.flush();
        log.warn("Item {} EXCLUÍDO", texto(entidade));
        eventos.publishEvent(ItemPedidoVendaEvent.de(ItemPedidoVendaEvent.Tipo.EXCLUIDO, entidade));
    }

    private ItemPedidoVenda buscarOuFalhar(Integer empresa, Integer filial, String tipo, Long pedido, Integer item) {
        ItemPedidoVendaId chave = chave(empresa, filial, tipo, pedido, item);
        return repository.findById(chave)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item não encontrado: " + texto(chave)));
    }

    private PedidoVenda buscarPedidoOuFalhar(ItemPedidoVendaId chave) {
        PedidoVendaId pedidoId = new PedidoVendaId(chave.getEmpresa(), chave.getFilial(), chave.getTipo(), chave.getPedido());
        return pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Pedido não encontrado: " + texto(pedidoId)));
    }

    private static ItemPedidoVendaId chave(Integer empresa, Integer filial, String tipo, Long pedido, Integer item) {
        return new ItemPedidoVendaId(empresa, filial, tipo.trim(), pedido, item);
    }

    private static String texto(ItemPedidoVendaId chave) {
        return chave.getEmpresa() + "/" + chave.getFilial() + "/" + chave.getTipo() + "/"
                + chave.getPedido() + "/" + chave.getItem();
    }

    private static String texto(ItemPedidoVenda item) {
        return item.getEmpresa() + "/" + item.getFilial() + "/" + item.getTipo() + "/"
                + item.getPedido() + "/" + item.getItem();
    }

    private static String texto(PedidoVendaId chave) {
        return chave.getEmpresa() + "/" + chave.getFilial() + "/" + chave.getTipo() + "/" + chave.getPedido();
    }
}