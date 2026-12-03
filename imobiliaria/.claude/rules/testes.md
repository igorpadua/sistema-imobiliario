---
paths:
  - "**/src/test/**"
---

# Testes

- **Teste antes do código (TDD), um cenário por vez:** escrever o cenário, ver o teste falhar, implementar o mínimo para ele passar e limpar o código com tudo verde.
  - Vale para o domínio e para as fatias. Na fatia o ciclo é mais lento, por causa do container, mas a ordem é a mesma.
  - Toda validação do domínio nasce de um teste vermelho. Por isso, remover uma validação faz algum teste falhar.
- **Domínio:** testes unitários puros, com `@ParameterizedTest` (com `name` legível) e `@CsvSource`/`@MethodSource`. Montar dados com Test Data Builders (`umImovel()...build()`). É onde fica a maior parte dos testes.
- **Fatia:** um teste de integração por caso de uso: MockMvc, Postgres via Testcontainers e verificação do evento no outbox. Usar `@Nested` para agrupar os cenários.
- **Persistência:** sempre Postgres real, nunca H2. Teste obrigatório: o RLS impede leitura entre tenants, verificado com `JdbcTemplate` (que ignora o filtro do Hibernate).
- **Usuário nos testes:** os testes conectam com o role da aplicação, não com o usuário padrão do container do Testcontainers, que é superuser e ignora o RLS. Com ele, os testes passariam sem exercitar o isolamento entre tenants.
- **Web e segurança:** `jwt()` do `spring-security-test`, com a configuração de segurança importada. Cobrir 401, 403 (tenant fora do token, papel sem permissão), 412 e 422.
- **Kafka:** Testcontainers com Awaitility, e `schema.registry.url=mock://teste`. Testar:
  - produção com o header `tenantId`;
  - idempotência (evento duplicado);
  - eventos fora de ordem.
- **Dublês:**
  - sem fake de repositório: os handlers são cobertos pelo teste de integração da fatia, com banco real;
  - fake em memória para o publicador de eventos;
  - Mockito só para bordas externas, com `@MockitoBean`.
- **ArchUnit:** agregados e value objects (classes na raiz de cada área, exceto as interfaces de repositório) não dependem de `org.springframework..`; uma fatia não depende de outra fatia.
- **Containers compartilhados:** declarados uma vez, como `@Bean` numa `@TestConfiguration(proxyBeanMethods = false)` em `infra/`, importada pelos testes com `@Import`. O Spring inicia e para o container com o contexto, e o cache de contexto faz os testes com a mesma configuração usarem o mesmo container. Um teste com configuração diferente (outro `@Import`, `@MockitoBean`, propriedades próprias) cria outro contexto e outro container.
  - A conexão vem de `@ServiceConnection`, exceto no Postgres. Lá o `@ServiceConnection` passaria o superuser do container e o database `test`, e nem o `withUsername` (que cria o `POSTGRES_USER` como superuser) nem o `withDatabaseName` (que faz o `CREATE DATABASE` do script de init falhar) resolvem. Por isso o Postgres usa um `DynamicPropertyRegistrar`, que aponta a URL para o database do serviço, conecta a aplicação com o role dela e o Flyway com o dono (#27).
  - O container do Postgres usa a imagem do compose e roda o script de `infra/postgres/docker-entrypoint-initdb.d/` pelo entrypoint da imagem, copiado com `withCopyFileToContainer`, porque o `withInitScript` executa via JDBC e não entende os meta-comandos do `psql` (`\getenv`, `\connect`). Ele também recebe o mesmo `POSTGRES_INITDB_ARGS` do compose, para ordenar texto igual (ICU `pt-BR`).
- **Cobertura:** JaCoCo, com relatório em HTML e XML a cada `test` e um piso de 80% de branches no módulo, que faz o build falhar. Classes geradas (como as do Avro, #34) ficam fora da conta. Outras classes sem regra só saem quando afetarem o piso: a `*Application`, por exemplo, não tem branches. O piso só serve para pegar teste esquecido. Ele não é meta: no TDD a cobertura alta é consequência, e não se escreve teste de getter ou de configuração para subir o número (#44).
