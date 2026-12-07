package br.com.frenteloja.api.cliente;

import br.com.frenteloja.api.cliente.config.ClienteProperties;
import br.com.frenteloja.api.cliente.dto.ClienteCreateRequest;
import br.com.frenteloja.api.cliente.dto.ClienteResponse;
import br.com.frenteloja.api.cliente.dto.ClienteUpdateRequest;
import br.com.frenteloja.api.cliente.entity.Cliente;
import br.com.frenteloja.api.cliente.event.ClienteEvent;
import br.com.frenteloja.api.cliente.mapper.ClienteMapper;
import br.com.frenteloja.api.cliente.repository.ClienteRepository;
import br.com.frenteloja.api.cliente.service.ClienteService;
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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

/** Teste unitário do service: sem Spring e sem banco (Mockito simula o repository). */
@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    ClienteRepository repository;
    @Mock
    ApplicationEventPublisher eventos;

    private ClienteService service(boolean permitirExclusao) {
        return new ClienteService(repository, new ClienteMapper(), eventos, new ClienteProperties(permitirExclusao));
    }

    private ClienteCreateRequest requisicao() {
        return new ClienteCreateRequest("900001", "JOAO", "JOAO LTDA", "123", "F",
                "RUA A", "10", "CENTRO", 1, 1, null, null, null, null);
    }

    @Test
    void incluirComCodigoExistenteLancaConflito() {
        when(repository.existsById("900001")).thenReturn(true);
        assertThrows(ConflitoException.class, () -> service(false).incluirCliente(requisicao()));
    }

    @Test
    void incluirAplicaPadroesDoBanco() {
        when(repository.existsById("900001")).thenReturn(false);
        when(repository.save(any(Cliente.class))).thenAnswer(i -> i.getArgument(0));

        ClienteResponse r = service(false).incluirCliente(requisicao());

        assertEquals("S", r.consumidFinal());
        assertEquals("S", r.contrConsumo());
        assertEquals("3", r.codRegTrib());
        assertEquals(BigDecimal.ZERO, r.valorCont());
        assertEquals(Boolean.FALSE, r.cepOk());
        verify(eventos).publishEvent(any(ClienteEvent.class));
    }

    @Test
    void procurarInexistenteLancaNaoEncontrado() {
        when(repository.findById("X")).thenReturn(Optional.empty());
        assertThrows(RecursoNaoEncontradoException.class, () -> service(false).procurarPorCodigo("X"));
    }

    @Test
    void deletarComExclusaoDesabilitadaNaoToca_noBanco() {
        assertThrows(OperacaoNaoPermitidaException.class, () -> service(false).deletarCliente("900001"));
        verifyNoInteractions(repository, eventos);
    }

    @Test
    void atualizarModificaEntidadeGerenciadaEPublicaEvento() {
        Cliente cliente = new Cliente();
        cliente.setCodCliente("900001");
        when(repository.findById("900001")).thenReturn(Optional.of(cliente));
        ClienteUpdateRequest request = new ClienteUpdateRequest("MARIA", "MARIA LTDA", "456", "J",
                "RUA B", "20", "CENTRO", 2, 2, null, null, null, null);

        ClienteResponse resposta = service(false).atualizarCliente("900001", request);

        assertEquals("MARIA", resposta.nomeCliente());
        assertEquals("MARIA LTDA", resposta.razSocial());
        verify(repository, never()).save(any(Cliente.class));
        verify(eventos).publishEvent(any(ClienteEvent.class));
    }

    @Test
    void deletarComExclusaoPermitidaRemoveEPublicaEvento() {
        Cliente cliente = new Cliente();
        cliente.setCodCliente("900001");
        cliente.setNomeCliente("JOAO");
        when(repository.findById("900001")).thenReturn(Optional.of(cliente));

        service(true).deletarCliente("900001");

        verify(repository).delete(cliente);
        verify(repository).flush();
        verify(eventos).publishEvent(any(ClienteEvent.class));
    }
}
