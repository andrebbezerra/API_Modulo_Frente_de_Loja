package br.com.frenteloja.api.pedido;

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
import br.com.frenteloja.api.pedido.service.ItemPedidoVendaService;
import br.com.frenteloja.api.shared.exception.ConflitoException;
import br.com.frenteloja.api.shared.exception.OperacaoNaoPermitidaException;
import br.com.frenteloja.api.shared.exception.RecursoNaoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemPedidoVendaServiceTest {

    @Mock
    ItemPedidoVendaRepository repository;
    @Mock
    PedidoVendaRepository pedidoRepository;
    @Mock
    ApplicationEventPublisher eventos;

    private ItemPedidoVendaService service(boolean permitirExclusao) {
        return new ItemPedidoVendaService(repository, pedidoRepository, new ItemPedidoVendaMapper(), eventos,
                new PedidoVendaProperties(permitirExclusao));
    }

    private ItemPedidoVendaCreateRequest requisicao() {
        return new ItemPedidoVendaCreateRequest(1, 1, "PED", 10L, 1, 123,
                new BigDecimal("2.0000"), null, new BigDecimal("25.5000"), null, null,
                null, null, null, null, null, null, null, null, null, null, null);
    }

    @Test
    void incluirComChaveExistenteLancaConflito() {
        when(repository.existsById(new ItemPedidoVendaId(1, 1, "PED", 10L, 1))).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service(false).incluirItem(requisicao()));

        verifyNoInteractions(pedidoRepository, eventos);
    }

    @Test
    void incluirSemPedidoExistenteLancaNaoEncontrado() {
        when(repository.existsById(new ItemPedidoVendaId(1, 1, "PED", 10L, 1))).thenReturn(false);
        when(pedidoRepository.findById(new PedidoVendaId(1, 1, "PED", 10L))).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service(false).incluirItem(requisicao()));

        verify(repository, never()).save(any(ItemPedidoVenda.class));
        verifyNoInteractions(eventos);
    }

    @Test
    void incluirMapeiaCamposAplicaPadroesEPublicaEvento() {
        when(repository.existsById(new ItemPedidoVendaId(1, 1, "PED", 10L, 1))).thenReturn(false);
        when(pedidoRepository.findById(new PedidoVendaId(1, 1, "PED", 10L)))
                .thenReturn(Optional.of(new PedidoVenda()));
        when(repository.save(any(ItemPedidoVenda.class))).thenAnswer(i -> i.getArgument(0));

        ItemPedidoVendaResponse resposta = service(false).incluirItem(requisicao());

        assertEquals(123, resposta.produto());
        assertEquals(new BigDecimal("2.0000"), resposta.qtd());
        assertEquals(new BigDecimal("25.5000"), resposta.vlrunit());
        assertEquals(BigDecimal.ZERO, resposta.desct());
        assertEquals(1, resposta.item());
        verify(eventos).publishEvent(any(ItemPedidoVendaEvent.class));
    }

    @Test
    void deletarComExclusaoDesabilitadaNaoAcessaRepositorios() {
        assertThrows(OperacaoNaoPermitidaException.class,
                () -> service(false).deletarItem(1, 1, "PED", 10L, 1));

        verifyNoInteractions(repository, pedidoRepository, eventos);
    }

    @Test
    void procurarItemInexistenteLancaNaoEncontrado() {
        when(repository.findById(new ItemPedidoVendaId(1, 1, "PED", 10L, 1))).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> service(false).procurarItem(1, 1, "PED", 10L, 1));
    }

    @Test
    void atualizarModificaItemEPublicaEvento() {
        ItemPedidoVenda item = new ItemPedidoVenda();
        item.setEmpresa(1);
        item.setFilial(1);
        item.setTipo("PED");
        item.setPedido(10L);
        item.setItem(1);
        when(repository.findById(new ItemPedidoVendaId(1, 1, "PED", 10L, 1))).thenReturn(Optional.of(item));
        ItemPedidoVendaUpdateRequest request = new ItemPedidoVendaUpdateRequest(456,
                new BigDecimal("3.0000"), null, new BigDecimal("30.0000"), null, null, null, null,
                null, null, null, null, null, null, null, null, null);

        ItemPedidoVendaResponse resposta = service(false).atualizarItem(1, 1, "PED", 10L, 1, request);

        assertEquals(456, resposta.produto());
        assertEquals(new BigDecimal("3.0000"), resposta.qtd());
        assertEquals(new BigDecimal("30.0000"), resposta.vlrunit());
        verify(eventos).publishEvent(any(ItemPedidoVendaEvent.class));
    }

    @Test
    void deletarComExclusaoPermitidaRemoveEPublicaEvento() {
        ItemPedidoVenda item = new ItemPedidoVenda();
        item.setEmpresa(1);
        item.setFilial(1);
        item.setTipo("PED");
        item.setPedido(10L);
        item.setItem(1);
        when(repository.findById(new ItemPedidoVendaId(1, 1, "PED", 10L, 1))).thenReturn(Optional.of(item));

        service(true).deletarItem(1, 1, "PED", 10L, 1);

        verify(repository).delete(item);
        verify(repository).flush();
        verify(eventos).publishEvent(any(ItemPedidoVendaEvent.class));
    }
}