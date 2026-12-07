package br.com.frenteloja.api.pedido;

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
import br.com.frenteloja.api.pedido.service.PedidoVendaService;
import br.com.frenteloja.api.shared.exception.ConflitoException;
import br.com.frenteloja.api.shared.exception.OperacaoNaoPermitidaException;
import br.com.frenteloja.api.shared.exception.RecursoNaoEncontradoException;
import br.com.frenteloja.api.shared.web.PaginaResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoVendaServiceTest {

    @Mock
    PedidoVendaRepository repository;
    @Mock
    ClienteRepository clienteRepository;
    @Mock
    ApplicationEventPublisher eventos;

    private PedidoVendaService service(boolean permitirExclusao) {
        return new PedidoVendaService(repository, clienteRepository, new PedidoVendaMapper(), eventos,
                new PedidoVendaProperties(permitirExclusao));
    }

    private PedidoVendaCreateRequest requisicao() {
        return new PedidoVendaCreateRequest(1, 1, " PED ", 10L, " 900001 ", null,
                null, null, null, null, null);
    }

    private Cliente cliente() {
        Cliente cliente = new Cliente();
        cliente.setCodCliente("900001");
        return cliente;
    }

    private PedidoVenda pedido() {
        PedidoVenda pedido = new PedidoVenda();
        pedido.setEmpresa(1);
        pedido.setFilial(1);
        pedido.setTipo("PED");
        pedido.setPedido(10L);
        pedido.setCliente(cliente());
        return pedido;
    }

    @Test
    void listarPedidosRetornaEnvelopePaginado() {
        PageRequest pageable = PageRequest.of(0, 20);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        PaginaResponse<PedidoVendaResponse> resposta = service(false).listarPedidos(pageable);

        assertEquals(0, resposta.totalElementos());
        assertEquals(20, resposta.tamanho());
        assertEquals(0, resposta.pagina());
    }

    @Test
    void procurarPedidoInexistenteLancaNaoEncontrado() {
        when(repository.findById(new PedidoVendaId(1, 1, "PED", 10L))).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class,
                () -> service(false).procurarPedido(1, 1, " PED ", 10L));
    }

    @Test
    void incluirPedidoComChaveExistenteLancaConflito() {
        when(repository.existsById(new PedidoVendaId(1, 1, "PED", 10L))).thenReturn(true);

        assertThrows(ConflitoException.class, () -> service(false).incluirPedido(requisicao()));

        verifyNoInteractions(clienteRepository, eventos);
    }

    @Test
    void incluirPedidoSemClienteExistenteLancaNaoEncontrado() {
        when(repository.existsById(new PedidoVendaId(1, 1, "PED", 10L))).thenReturn(false);
        when(clienteRepository.findById("900001")).thenReturn(Optional.empty());

        assertThrows(RecursoNaoEncontradoException.class, () -> service(false).incluirPedido(requisicao()));

        verify(repository, never()).save(any(PedidoVenda.class));
        verifyNoInteractions(eventos);
    }

    @Test
    void incluirPedidoAplicaPadroesEPublicaEvento() {
        when(repository.existsById(new PedidoVendaId(1, 1, "PED", 10L))).thenReturn(false);
        when(clienteRepository.findById("900001")).thenReturn(Optional.of(cliente()));
        when(repository.save(any(PedidoVenda.class))).thenAnswer(i -> i.getArgument(0));

        PedidoVendaResponse resposta = service(false).incluirPedido(requisicao());

        assertEquals(1, resposta.empresa());
        assertEquals("PED", resposta.tipo());
        assertEquals("900001", resposta.cliente());
        assertEquals(0, resposta.vendedor());
        assertEquals(BigDecimal.ZERO, resposta.entrada());
        verify(eventos).publishEvent(any(PedidoVendaEvent.class));
    }

    @Test
    void atualizarPedidoModificaEntidadeGerenciadaEPublicaEvento() {
        PedidoVenda pedido = pedido();
        when(repository.findById(new PedidoVendaId(1, 1, "PED", 10L))).thenReturn(Optional.of(pedido));
        PedidoVendaUpdateRequest request = new PedidoVendaUpdateRequest(null, null, 2, null,
                new BigDecimal("5.00"), null, null);

        PedidoVendaResponse resposta = service(false).atualizarPedido(1, 1, "PED", 10L, request);

        assertEquals(2, resposta.vendedor());
        assertEquals(new BigDecimal("5.00"), resposta.desconto());
        verify(repository, never()).save(any(PedidoVenda.class));
        verify(eventos).publishEvent(any(PedidoVendaEvent.class));
    }

    @Test
    void deletarComExclusaoDesabilitadaNaoAcessaRepositorios() {
        assertThrows(OperacaoNaoPermitidaException.class,
                () -> service(false).deletarPedido(1, 1, "PED", 10L));

        verifyNoInteractions(repository, clienteRepository, eventos);
    }

    @Test
    void deletarComExclusaoPermitidaRemoveEPublicaEvento() {
        PedidoVenda pedido = pedido();
        when(repository.findById(new PedidoVendaId(1, 1, "PED", 10L))).thenReturn(Optional.of(pedido));

        service(true).deletarPedido(1, 1, "PED", 10L);

        verify(repository).delete(pedido);
        verify(repository).flush();
        verify(eventos).publishEvent(any(PedidoVendaEvent.class));
    }
}