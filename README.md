# Sistema de Estoque (API REST)

API REST em Java com Spring Boot para controle de estoque de pequenos negócios. Ela cadastra produtos, categorias, fornecedores e clientes, guarda a quantidade de cada produto em cada estoque e registra compras (entradas) e vendas (saídas), com login por JWT e permissões por perfil.

Projeto de estudo e portfólio, em desenvolvimento.

## Demonstração online

**Swagger:** https://sistemaestoque-java-4ac8.onrender.com/swagger-ui/index.html

> ⏳ A API está no plano gratuito do Render, que coloca o serviço em repouso quando ninguém usa. A **primeira requisição pode levar cerca de 1 minuto** enquanto ele "acorda". Depois disso, as respostas ficam rápidas.

Abrir a URL base (`/`) leva direto ao Swagger.

## Tecnologias

- Java 21
- Spring Boot 4.0.1 (Web MVC, Data JPA, Validation, Security)
- PostgreSQL
- JWT com a biblioteca `java-jwt` (auth0), algoritmo HS256
- Bucket4j (limite de requisições)
- springdoc-openapi (Swagger UI)
- Lombok
- Maven (com Maven Wrapper, não precisa instalar o Maven)
- Docker e Docker Compose
- GitHub Actions (CI)
- JUnit 5, Mockito e MockMvc (testes)

## Funcionalidades

- **Autenticação**: cadastro e login. A senha é guardada com BCrypt. O login devolve um *access token* (JWT, válido por 15 minutos) e um *refresh token* (válido por 7 dias).
- **Refresh e logout**: `/auth/refresh` troca o refresh token por um par novo e invalida o antigo (rotação). `/auth/logout` revoga o refresh token. No banco, o refresh token fica salvo só como hash SHA-256.
- **Usuários**: o ADMIM lista todos os usuários. Cada usuário pode ver e atualizar a própria conta (e-mail e senha).
- **Produtos**: cadastro, listagem paginada, busca por id, atualização, ativação e desativação (o produto não é apagado, só fica inativo). O código do produto é único.
- **Categorias**: cadastro, listagem, busca, atualização e exclusão. Uma categoria com produtos não pode ser apagada.
- **Fornecedores e clientes**: ficam na mesma entidade, separados pelo campo `tipo` (`FORNECEDOR` ou `CLIENTE`). Valida CPF (11 números), telefone (10 ou 11 números) e e-mail, que não podem se repetir. Podem ser ativados e desativados.
- **Estoques**: cada estoque tem nome, produto e quantidade (nunca negativa). Não pode haver dois estoques com o mesmo nome para o mesmo produto, e só é possível apagar um estoque com quantidade zero.
- **Compras**: entrada de produtos vindos de um fornecedor.
- **Vendas**: saída de produtos para um cliente.
- **Listagens paginadas** (10 itens por página por padrão), com os parâmetros `page`, `size` e `sort`.
- **Limite de requisições**: no máximo 5 por minuto, por IP, em `/auth/login`, `/auth/cadastrar` e `/auth/refresh`. Acima disso, a API responde `429` com o cabeçalho `Retry-After`.

### Regras de negócio

**Compra**
- Nasce como `PENDENTE`, com um código gerado automaticamente.
- O fornecedor precisa ser do tipo `FORNECEDOR`.
- A data de recebimento não pode ser anterior à data da compra.
- Só compras `PENDENTE` podem ser editadas, efetivadas ou canceladas.
- Ao efetivar (`/compras/comprar/{id}`), a quantidade é somada ao estoque e a compra passa a `COMPRADO`.

**Venda**
- Nasce como `PENDENTE`, com um código gerado automaticamente.
- O cliente precisa ser do tipo `CLIENTE`.
- A quantidade não pode ser maior que a disponível no estoque.
- Só vendas `PENDENTE` podem ser editadas, efetivadas ou canceladas.
- Ao efetivar (`/vendas/vender/{id}`), a quantidade é descontada do estoque e a venda passa a `VENDIDO`.

## Como usar a demonstração

1. Abra o [Swagger](https://sistemaestoque-java-4ac8.onrender.com/swagger-ui/index.html) e espere carregar (veja o aviso acima).
2. **Cadastre um usuário** em `POST /auth/cadastrar`, clicando em *Try it out*:
   ```json
   {
     "nome": "Seu Nome",
     "email": "voce@exemplo.com",
     "senha": "umaSenhaForte"
   }
   ```
   A senha precisa ter entre 8 e 72 caracteres. Todo cadastro novo recebe o perfil `USUARIO`.
3. **Faça login** em `POST /auth/login`:
   ```json
   {
     "email": "voce@exemplo.com",
     "senha": "umaSenhaForte"
   }
   ```
4. **Copie o token**: na resposta, copie o valor de `accessToken` (sem as aspas).
5. **Autorize**: clique no botão **Authorize** (cadeado no topo da página), cole o token e confirme. Não precisa escrever `Bearer`, o Swagger acrescenta sozinho.
6. Pronto: as rotas protegidas passam a funcionar. O token vale 15 minutos. Depois disso, faça login de novo ou use `POST /auth/refresh` com o `refreshToken`.

> Na demonstração você entra como `USUARIO`. Criar, alterar e apagar **categorias** e **estoques** exige o perfil `ADMIM` e devolve `403` para um usuário comum.

## Principais endpoints

Nas rotas protegidas, envie o cabeçalho `Authorization: Bearer <token>`. Sem token, ou com token inválido, a resposta é `401`. Com token, mas sem permissão, é `403`. Qualquer rota que não esteja nesta lista é negada.

| Método | Rota | Descrição | Autenticação |
|---|---|---|---|
| GET | `/` | Redireciona para o Swagger | Pública |
| POST | `/auth/cadastrar` | Cria um usuário (perfil `USUARIO`) | Pública |
| POST | `/auth/login` | Devolve o access token e o refresh token | Pública |
| POST | `/auth/refresh` | Troca o refresh token por um par novo | Pública |
| POST | `/auth/logout` | Revoga o refresh token | Pública |
| GET | `/usuarios` | Lista os usuários | `ADMIM` |
| GET | `/usuarios/{id}` | Busca um usuário | Dono da conta ou `ADMIM` |
| PUT | `/usuarios/{id}` | Atualiza e-mail e/ou senha | Dono da conta ou `ADMIM` |
| POST | `/produtos/cadastro` | Cadastra um produto | `USUARIO` ou `ADMIM` |
| GET | `/produtos/listar` | Lista os produtos (paginado) | `USUARIO` ou `ADMIM` |
| GET | `/produtos/buscar/{id}` | Busca um produto | `USUARIO` ou `ADMIM` |
| PUT | `/produtos/atualizar/{id}` | Atualiza um produto | `USUARIO` ou `ADMIM` |
| PATCH | `/produtos/ativar/{id}` e `/produtos/desativar/{id}` | Ativa ou desativa um produto | `USUARIO` ou `ADMIM` |
| POST | `/Categoria/cadastrar` | Cadastra uma categoria | `ADMIM` |
| GET | `/Categoria/listar` e `/Categoria/buscar/{id}` | Lista ou busca categorias | `USUARIO` ou `ADMIM` |
| PUT | `/Categoria/atualizar/{id}` | Atualiza uma categoria | `ADMIM` |
| DELETE | `/Categoria/deletar/{id}` | Apaga uma categoria sem produtos | `ADMIM` |
| POST | `/fornecedores/cadastrar` | Cadastra um fornecedor ou cliente | `USUARIO` ou `ADMIM` |
| GET | `/fornecedores/listar?tipo=` | Lista, com filtro opcional por tipo | `USUARIO` ou `ADMIM` |
| GET | `/fornecedores/fornecedor/{id}` e `/fornecedores/cliente/{id}` | Busca um fornecedor ou um cliente | `USUARIO` ou `ADMIM` |
| PUT | `/fornecedores/atualizar/{id}` | Atualiza um fornecedor ou cliente | `USUARIO` ou `ADMIM` |
| PATCH | `/fornecedores/ativar/{id}` e `/fornecedores/desativar/{id}` | Ativa ou desativa | `USUARIO` ou `ADMIM` |
| POST | `/estoque/cadastrar` | Cadastra um estoque | `ADMIM` |
| GET | `/estoque/listar` e `/estoque/buscar/{id}` | Lista ou busca estoques | `USUARIO` ou `ADMIM` |
| PUT | `/estoque/atualizar/{id}` | Atualiza um estoque | `ADMIM` |
| DELETE | `/estoque/deletar/{id}` | Apaga um estoque com quantidade zero | `ADMIM` |
| POST | `/compras/cadastrar` | Registra uma compra pendente | `USUARIO` ou `ADMIM` |
| GET | `/compras/listar?estado=&estoqueId=` | Lista, com filtro opcional por estado ou por estoque | `USUARIO` ou `ADMIM` |
| GET | `/compras/buscar/{id}` | Busca uma compra | `USUARIO` ou `ADMIM` |
| PUT | `/compras/atualizar/{id}` | Edita uma compra pendente | `USUARIO` ou `ADMIM` |
| PATCH | `/compras/comprar/{id}` e `/compras/cancelar/{id}` | Efetiva ou cancela | `USUARIO` ou `ADMIM` |
| POST | `/vendas/cadastrar` | Registra uma venda pendente | `USUARIO` ou `ADMIM` |
| GET | `/vendas/listar?venda=` | Lista, com filtro opcional por estado | `USUARIO` ou `ADMIM` |
| GET | `/vendas/buscar/{id}` | Busca uma venda | `USUARIO` ou `ADMIM` |
| PUT | `/vendas/atualizar/{id}` | Edita uma venda pendente | `USUARIO` ou `ADMIM` |
| PATCH | `/vendas/vender/{id}` e `/vendas/cancelar/{id}` | Efetiva ou cancela | `USUARIO` ou `ADMIM` |

O Swagger (`/swagger-ui/index.html`, `/swagger-ui.html` e `/v3/api-docs`) também é público.

## Estrutura do projeto

O código é organizado **por domínio**: cada pasta reúne tudo de um assunto.

```
src/main/java/guilherme/SistemaEstoque_java
├── auth          # cadastro, login, refresh e logout (AuthController e AuthService)
├── jwt           # geração e validação do JWT, filtro JWT, refresh token e limite de requisições
├── usuario       # entidade Usuario, perfis (USUARIO e ADMIM) e UsuarioController
├── produto
├── categoria
├── fornecedor    # fornecedores e clientes
├── estoque
├── compra
├── venda
├── transferencia # entidade e regras (ainda sem controller, veja "Próximos passos")
└── config        # segurança (SecurityConfig), Swagger (OpenApiConfig) e redirecionamento da raiz

src/main/resources/application.properties   # configuração (lê os segredos de variáveis de ambiente)
src/test/java/...                            # testes
Dockerfile                                   # imagem da aplicação
docker-compose.yml                           # PostgreSQL para desenvolvimento local
.github/workflows/ci.yml                     # CI: compila e roda os testes a cada push e pull request
```

Dentro de cada domínio, as camadas são:

- **Controller**: recebe a requisição HTTP e devolve a resposta.
- **Service**: aplica as regras de negócio.
- **Repository**: acessa o banco (Spring Data JPA).
- **Entidade**: a classe mapeada para a tabela.
- **Request / Response**: objetos de entrada e saída, para não expor as entidades direto na API.

## Como rodar localmente

### Pré-requisitos

- JDK 21
- Docker e Docker Compose, para subir o PostgreSQL. Também dá para usar um PostgreSQL instalado na máquina, com um banco `estoque` na porta `5433`.
- Git

### Variáveis de ambiente

| Variável | Para que serve |
|---|---|
| `DB_USUARIO` | Usuário do PostgreSQL. O `docker-compose.yml` também usa esse valor para criar o usuário do banco. |
| `DB_SENHA` | Senha desse usuário. |
| `JWT_SECRET` | Chave secreta usada para assinar e validar os tokens JWT. Use um valor longo e aleatório (no mínimo 32 caracteres). Para gerar um: `openssl rand -base64 48`. |
| `SPRING_DATASOURCE_URL` | *(Opcional)* URL JDBC do banco. Se não for definida, a aplicação usa `jdbc:postgresql://localhost:5433/estoque`, que está no `application.properties`. |

A aplicação lê essas variáveis do ambiente ou de um arquivo `.env` na raiz do projeto. O `.env` já está no `.gitignore` e nunca deve ir para o GitHub.

### Passo a passo

1. Clone o repositório:
   ```bash
   git clone https://github.com/devguisousa/SistemaEstoque_java.git
   cd SistemaEstoque_java
   ```
2. Crie o arquivo `.env` na raiz, com os seus próprios valores:
   ```properties
   DB_USUARIO=
   DB_SENHA=
   JWT_SECRET=
   ```
3. Suba o PostgreSQL (fica disponível em `localhost:5433`, banco `estoque`):
   ```bash
   docker compose up -d
   ```
4. Rode a aplicação:
   ```bash
   ./mvnw spring-boot:run
   ```
5. Abra http://localhost:8080. Você vai ser levado ao Swagger.

As tabelas são criadas e atualizadas automaticamente pelo Hibernate (`spring.jpa.hibernate.ddl-auto=update`).

Todo usuário cadastrado pela API recebe o perfil `USUARIO`. Para ter um `ADMIM` no ambiente local, altere o perfil direto no banco:

```sql
UPDATE usuarios SET tipo_usuario = 'ADMIM' WHERE email = 'voce@exemplo.com';
```

## Como rodar com Docker

O `docker-compose.yml` sobe **só o PostgreSQL** (passo 3 acima). Para rodar também a aplicação dentro de um container:

```bash
# 1. Gerar a imagem (o Dockerfile compila o projeto com Maven e monta uma imagem só com o JRE)
docker build -t sistema-estoque .

# 2. Com o PostgreSQL do docker compose rodando, iniciar a aplicação
docker run --rm --network host --env-file .env sistema-estoque
```

A opção `--network host` permite que o container acesse o PostgreSQL em `localhost:5433` (funciona no Linux). Em outros sistemas, passe `-p 8080:8080` e defina `SPRING_DATASOURCE_URL` apontando para o endereço do banco.

## Deploy (Render + Neon)

- **Aplicação**: hospedada no [Render](https://render.com), que gera a imagem a partir do `Dockerfile` do repositório.
- **Banco**: PostgreSQL gerenciado no [Neon](https://neon.tech).
- **Configuração**: no painel do Render ficam as variáveis `DB_USUARIO`, `DB_SENHA` e `JWT_SECRET`, além de `SPRING_DATASOURCE_URL` com a URL JDBC do Neon (formato `jdbc:postgresql://<host>/<banco>?sslmode=require`). Nenhum segredo fica no código.

## Testes

```bash
# Todos os testes. O teste de carregamento do contexto precisa do PostgreSQL rodando e das variáveis de ambiente.
docker compose up -d
./mvnw clean test

# Só os testes que não precisam de banco (segurança e JWT)
./mvnw clean test -Dtest='SecurityConfigTest*,JwtServiceTest'
```

O que está coberto:

- `SecurityConfigTest` (no arquivo `AuthServiceTest.java`): verifica, com MockMvc, quais rotas cada perfil (visitante, `USUARIO`, `ADMIM`) consegue acessar, o redirecionamento da raiz e o limite de tentativas de login.
- `JwtServiceTest`: geração e validação do token (token inválido, alterado ou assinado com outra chave).
- `SistemaEstoqueJavaApplicationTests`: verifica se a aplicação sobe.

Use `clean` antes de `test`: se uma classe de teste for apagada, o `.class` antigo pode continuar em `target/` e ser executado.

A CI (GitHub Actions) roda `mvn verify` com um PostgreSQL de teste a cada push e pull request na `master`.

## Próximos passos

- [ ] Criar o `TransferenciaController` e fazer a transferência mover as quantidades entre os estoques (hoje o service só muda o estado).
- [ ] Tratamento global de exceções, para que erros de regra de negócio devolvam uma mensagem clara (400/404/409) em vez de erro 500.
- [ ] Versionar o banco com migrations do Flyway (a dependência já está no projeto, mas a pasta `db/migration` está vazia e o esquema é gerado pelo Hibernate).
- [ ] Preencher o campo `quantidade` na resposta de estoque (hoje vem `null`).
- [ ] Testes das regras de negócio dos services (compra, venda, estoque).
- [ ] Revisar as permissões de escrita em produtos e fornecedores, que hoje qualquer `USUARIO` pode alterar.

## Autor

**Guilherme**

- GitHub: [github.com/devguisousa](https://github.com/devguisousa)
- LinkedIn: [linkedin.com/in/guilhermesousa-dev](https://www.linkedin.com/in/guilhermesousa-dev)
