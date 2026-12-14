# Desafio: testes com Mockito e MockMvc

## Contexto

O Mission Control ganhou um endpoint que avalia se uma missão está pronta para o lançamento. O código de produção já foi implementado, mas ainda não possui testes automatizados.

Seu trabalho é criar testes para duas camadas diferentes:

1. testar a regra de negócio de `AvaliacaoMissaoService` como uma unidade isolada;
2. testar o contrato HTTP de `AvaliacaoMissaoController` com MockMvc.

Não altere as classes de produção para fazer os testes passarem.

---

## Parte 1 — Teste unitário do service com Mockito

Crie o arquivo:

```text
src/test/java/br/com/infnet/missioncontrol/service/AvaliacaoMissaoServiceTest.java
```

`AvaliacaoMissaoService` depende de `MissaoService`. O teste não deve usar o objeto real nem carregar o contexto do Spring.

Use:

- `@ExtendWith(MockitoExtension.class)`;
- `@Mock` em `MissaoService`;
- `@InjectMocks` em `AvaliacaoMissaoService`;
- `when(...).thenReturn(...)` para controlar o retorno do mock;
- `verify(...)` para comprovar a interação com o mock;
- asserções do JUnit 5.

### Método que deve ser mockado

```java
missaoService.buscarPeloId(id)
```

O teste unitário deve chamar o método real abaixo:

```java
avaliacaoMissaoService.avaliar(id)
```

### Regras do service

Uma missão está pronta para lançamento somente quando:

- possui status `PLANEJADA`;
- possui pelo menos um tripulante;
- o ano de lançamento é igual ou posterior ao ano atual.

Além disso:

- ID nulo, igual a zero ou negativo deve gerar `IllegalArgumentException`;
- missão inexistente deve gerar `NoSuchElementException`;
- a consulta deve delegar a busca a `MissaoService.buscarPeloId(id)`.

### Cenários obrigatórios

- [ ] Retornar `prontaParaLancamento = true` para uma missão válida.
- [ ] Retornar `false` quando o status não for `PLANEJADA`.
- [ ] Retornar `false` quando a lista de tripulantes estiver vazia.
- [ ] Retornar `false` quando o lançamento estiver no passado.
- [ ] Lançar `IllegalArgumentException` para ID zero ou negativo.
- [ ] Lançar `NoSuchElementException` quando o mock retornar `null`.
- [ ] Verificar que `buscarPeloId(id)` foi chamado exatamente uma vez em uma avaliação válida.
- [ ] Verificar que `buscarPeloId(...)` não foi chamado quando o ID for inválido.

### Esqueleto sugerido

```java
@ExtendWith(MockitoExtension.class)
class AvaliacaoMissaoServiceTest {

    @Mock
    private MissaoService missaoService;

    @InjectMocks
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    @DisplayName("descrição do comportamento")
    void nomeDoTeste() {
        // Arrange

        // Act

        // Assert
    }
}
```

> Não use `@SpringBootTest` nem `MockMvc` nesta parte. Este é um teste unitário.

---

## Parte 2 — Teste do controller com MockMvc

Crie o arquivo:

```text
src/test/java/br/com/infnet/missioncontrol/controller/AvaliacaoMissaoControllerTest.java
```

Use:

- `@WebMvcTest(AvaliacaoMissaoController.class)`;
- `MockMvc` com `@Autowired`;
- `@MockitoBean` em `AvaliacaoMissaoService`;
- `when(...).thenReturn(...)` ou `thenThrow(...)`;
- `jsonPath(...)` para verificar o JSON;
- `status()` para verificar o status HTTP;
- `verify(...)` para comprovar a chamada ao service.

### Método que deve ser mockado no teste do controller

```java
avaliacaoMissaoService.avaliar(id)
```

O endpoint disponível é:

```http
GET /avaliacoes/missoes/{id}
```

### Contrato HTTP

| Situação | Status | Corpo esperado |
|---|---:|---|
| Missão avaliada | `200 OK` | `missaoId`, `prontaParaLancamento` e `mensagem` |
| ID inválido | `400 Bad Request` | `message` com a descrição do erro |
| Missão inexistente | `404 Not Found` | `message` com a descrição do erro |

### Cenários obrigatórios

- [ ] Retornar `200 OK` para uma avaliação bem-sucedida.
- [ ] Validar os três campos do JSON com `jsonPath`.
- [ ] Retornar `400 Bad Request` quando o service lançar `IllegalArgumentException`.
- [ ] Retornar `404 Not Found` quando o service lançar `NoSuchElementException`.
- [ ] Verificar que `avaliar(id)` foi chamado exatamente uma vez.

### Esqueleto sugerido

```java
@WebMvcTest(AvaliacaoMissaoController.class)
class AvaliacaoMissaoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AvaliacaoMissaoService avaliacaoMissaoService;

    @Test
    @DisplayName("descrição do comportamento HTTP")
    void nomeDoTeste() throws Exception {
        // Arrange

        // Act e Assert
    }
}
```

> No teste do controller, não instancie o controller com `new` e não use o `AvaliacaoMissaoService` real.

---

## Critérios de aceite

- [ ] Todos os testes executam com `./mvnw test`.
- [ ] Os testes do service não carregam o Spring.
- [ ] Os testes do controller usam somente o recorte MVC necessário.
- [ ] Os mocks controlam dependências, mas a classe que está sendo testada permanece real.
- [ ] Cada teste é independente e possui nome descritivo.
- [ ] Há verificações tanto de resultado quanto de interação.

## Dica

Pense sempre em qual classe está sob teste:

- no teste de `AvaliacaoMissaoService`, o service é real e `MissaoService` é mock;
- no teste de `AvaliacaoMissaoController`, o controller é real e `AvaliacaoMissaoService` é mock.
