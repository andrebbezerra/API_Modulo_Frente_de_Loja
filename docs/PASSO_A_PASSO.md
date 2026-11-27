# Passo a passo: o que foi construído e como replicar

## 1. Visão geral do fluxo de uma requisição

```
Cliente HTTP
  -> RequestLoggingFilter   (gera requestId, loga)
  -> Spring Security        (autentica o usuário e confere o perfil)
  -> ClienteController      (@Valid valida o DTO; chama o service)
  -> ClienteService         (@Transactional; regras; publica evento)
  -> ClienteRepository      (Spring Data JPA -> Hibernate -> SQL)
  -> PostgreSQL
  <- DTO de resposta (record) <- GlobalExceptionHandler cuida dos erros
```

## 2. Decisões de arquitetura (e por quê)

| Decisão | Motivo |
|---|---|
| Pacote por funcionalidade (`cliente/`) | Tudo de um módulo fica junto; replicar = copiar a pasta |
| Camadas controller/service/repository | Cada uma com uma responsabilidade; testável isoladamente |
| DTOs com `record` | A API não expõe a tabela de 170 colunas; imutável e conciso |
| Mapper manual | Sem mágica, fácil de entender; depois você pode migrar para MapStruct |
| `ddl-auto: none`, sem Flyway | Proibido alterar a estrutura da base legada |
| Mapear só PK + NOT NULL | Pedido do projeto; INSERT/UPDATE não tocam nas outras colunas |
| Segurança Basic em memória | Não há tabela de usuários e não podemos criar; evolui para JWT/OAuth2 |
| Eventos `AFTER_COMMIT` para Kafka | Nunca publicar algo que sofreu rollback |

## 3. Arquivo por arquivo (ordem em que foram criados)

1. **`pom.xml`**: dependências (web, jpa, validation, security, actuator, kafka, postgres, lombok, springdoc).
2. **`application.yml` / `application-dev.yml`**: conexão por variáveis de ambiente, paginação (50 por padrão, máximo 100), `open-in-view: false`, perfil dev local.
3. **`entity/Cliente.java`**: `@Entity @Table(name="crcli", schema="public")`; `@Id` na PK `cod_cliente`; um `@Column` por coluna NOT NULL, com os mesmos tamanhos do banco. Os comentários explicam por que as colunas não mapeadas ficam seguras.
4. **`repository/ClienteRepository.java`**: `interface ... extends JpaRepository<Cliente, String>`. Zero código: o Spring gera `findAll(Pageable)`, `findById`, `existsById`, `save`, `delete`.
5. **`dto/*`**: `ClienteCreateRequest`, `ClienteUpdateRequest`, `ClienteResponse` + Bean Validation (`@NotBlank`, `@Size`, `@Pattern`...) espelhando tamanhos e CHECKs do banco.
6. **`mapper/ClienteMapper.java`**: converte DTO <-> entidade e aplica os padrões que o banco usaria (`S`, `3`, `0`, datas de hoje).
7. **`service/ClienteService.java`**: regras e transações.
8. **`controller/ClienteController.java`**: os 5 endpoints.
9. **`shared/exception/*`**: exceções de negócio + `GlobalExceptionHandler` (RFC 9457).
10. **`config/SecurityConfig.java`**: filtro de segurança, usuários, BCrypt.
11. **`config/OpenApiConfig.java`**: título e botão Authorize do Swagger.
12. **`config/RequestLoggingFilter.java`**: `requestId` no MDC.
13. **`event/*`**: `ClienteEvent` + `ClienteKafkaPublisher` (só ativo com `app.kafka.enabled=true`).
14. **Testes** em `src/test`.

## 4. Conceitos-chave (o que cai em entrevista)

- **Injeção de dependência por construtor** (`@RequiredArgsConstructor` + campos `final`).
- **JPA/Hibernate**: entidade gerenciada, *dirty checking* (no `atualizarCliente` não há `save()`: a alteração é detectada e o UPDATE sai no commit), `@Transactional`.
- **`save()` com PK atribuída**: o Spring Data faz um SELECT e depois INSERT ou UPDATE. Por isso o `incluirCliente` checa `existsById` antes: sem isso, um código repetido viraria um UPDATE silencioso.
- **Paginação**: `Pageable` + `Page`. O `Page` faz um `COUNT(*)` extra, que numa tabela grande custa caro; se virar problema, troque por `Slice`.
- **Por que não retornar a entidade?** Acoplamento com o banco e exposição de dados.
- **Bean Validation vs. regras do banco**: valida-se na borda (400 amigável) e o banco continua sendo a última barreira (409).
- **Idempotência/códigos HTTP**: POST 201 + `Location`, PUT 200, DELETE 204, 404, 409.

## 5. Como replicar para outro módulo (ex.: Pedido)

1. Peça o DDL da tabela e identifique PK e colunas NOT NULL (ignore o resto).
2. Copie a pasta `cliente/` para `pedido/` e renomeie classes e pacotes.
3. **Entity**: ajuste `@Table`, `@Id` e os `@Column`. Se a PK vier de sequence, use `@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = ...)` + `@SequenceGenerator` com o nome da sequence real (`allocationSize = 1` se o incremento for 1).
4. **Relacionamento (pedido -> cliente, pedido -> itens)**: comece só com a coluna de FK (`Integer`/`String`). Evolua para `@ManyToOne(fetch = LAZY)` e `@OneToMany` quando precisar navegar. Cuidado com o problema N+1.
5. **DTOs**: reescreva os campos e as validações conforme os CHECK/tamanhos do banco.
6. **Mapper**: defina quais padrões aplicar nas colunas NOT NULL com DEFAULT.
7. **Service**: regras do pedido (ex.: o cliente existe? está ativo?). Para pedido + itens, crie o pedido e os itens **na mesma transação**.
8. **Controller**: troque o `@RequestMapping` para `/api/v1/pedidos`; itens podem ser sub-recurso: `/api/v1/pedidos/{id}/itens`.
9. **SecurityConfig**: as regras `/api/**` já cobrem o novo módulo.
10. **Testes**: copie `ClienteServiceTest` e adapte.

## 6. Cuidados com a base real

- Teste primeiro no banco local (`docker compose up -d`, perfil `dev`).
- Antes de rodar contra a base real, use um usuário de banco com permissão mínima.
- A senha do banco foi compartilhada em chat durante o planejamento: **troque-a**; e evite expor a porta 5432 à internet (libere só o seu IP / use VPN).
- `permitir-exclusao-fisica=true` só em teste. Em produção, considere exclusão lógica (descobrir com o time qual coluna/valor, como `situacao`, representa "inativo").

## 7. Próximos passos de estudo

- Trocar Basic por JWT / OAuth2 Resource Server.
- Testes de integração com Testcontainers.
- MapStruct, cache (Caffeine/Redis), Resilience4j.
- Dockerfile, CI com GitHub Actions, métricas com Micrometer/Prometheus.
