package br.com.frenteloja.api.cliente.repository;

import br.com.frenteloja.api.cliente.entity.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository = acesso a dados. Só declaramos a interface; o Spring Data gera a implementação.
 * JpaRepository<Cliente, String> -> entidade Cliente, tipo da PK = String.
 * Já vem pronto: findAll(Pageable), findById, existsById, save, delete...
 * Consultas customizadas entram aqui (ex.: Optional<Cliente> findByCgc(String cgc);).
 */
public interface ClienteRepository extends JpaRepository<Cliente, String> {
}
