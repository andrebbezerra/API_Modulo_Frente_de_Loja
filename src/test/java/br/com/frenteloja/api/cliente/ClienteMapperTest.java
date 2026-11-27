package br.com.frenteloja.api.cliente;

import br.com.frenteloja.api.cliente.dto.ClienteCreateRequest;
import br.com.frenteloja.api.cliente.entity.Cliente;
import br.com.frenteloja.api.cliente.mapper.ClienteMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ClienteMapperTest {

    @Test
    void toEntityRemoveEspacosDoCodigoEPreencheDatas() {
        ClienteCreateRequest r = new ClienteCreateRequest(" 900001 ", "JOAO", "JOAO LTDA", "123", "J",
                "RUA A", "10", "CENTRO", 1, 1, "N", "N", "1", null);

        Cliente c = new ClienteMapper().toEntity(r);

        assertEquals("900001", c.getCodCliente());
        assertEquals("N", c.getConsumidFinal());   // valor informado é respeitado
        assertNotNull(c.getDataCadastro());
        assertNotNull(c.getUltAtual());
    }
}
