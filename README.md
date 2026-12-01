 <div align="center">

# LP2627_E3_C2 – Achados e Perdidos
### Componente 2: Serviço Web e API REST


Laboratório de Programação — 2026/2027

**1º Ciclo - Licenciatura em Engenharia Informática — Universidade Portucalense**

</div>

---

## Descrição e objetivo

O projeto **Achados e Perdidos** consiste no desenvolvimento de uma aplicação, em arquitetura cliente-servidor, para a gestão de itens perdidos e achados. O desenvolvimento segue uma metodologia ágil baseada em SCRUM e está dividido em 3 componentes, cada uma correspondente a um Sprint:

- **Componente 1 (Sprint 1) — Dados e Persistência**: modelação de dados e mapeamento objeto-relacional com Hibernate, numa aplicação Java/Maven.
- **Componente 2 (Sprint 2) — API REST**: desenvolvimento de uma API RESTful com Spring Boot, testada com Postman e documentada com OpenAPI.
- **Componente 3 (Sprint 3) — Cliente JavaFX**: aplicação cliente com interface gráfica em JavaFX, integrada com a API REST.

### Objetivo desta componente
Este repositório corresponde à Componente 2. O objetivo é desenvolver uma API RESTful utilizando Spring Boot e Maven, que funcione como um serviço web para gerir a aplicação. Esta componente aplica as regras de negócio no servidor e reutiliza as entidades e os mapeamentos JPA da Componente 1 para aceder e interagir com a base de dados MySQL. A componente implementa endpoints HTTP para a realização de operações sobre os recursos, acompanhados de validação de dados, tratamento de erros e documentação com OpenAPI, sendo a API testada através de coleções no Postman.


## Equipa 3

| Nome | Nº Aluno |
|---|---|
| Ana Clara Pereira Souto | 53986 |
| António Jorge Campos dos Santos | 47303 |
| Guilherme Tomé da Silva | 50755 |
| João Gonçalo Guedes Pinto | 53255 |
| Mathias Fernando Concha Pando | 53035 |

---

<div align="center"> 
 
## PROJETO C2
 
</div>

 
### Entidades principais

| Entidade | Descrição |
|---|---|
| Utilizador | Pessoa registada na aplicação (tipo Normal ou Gestor) |
| Anuncio | Superclasse dos anúncios de objetos |
| AnuncioPerdido | Anúncio de um objeto perdido |
| AnuncioEncontrado | Anúncio de um objeto encontrado, com a respetiva localização |
| Chat | Conversa entre utilizadores sobre um anúncio |
| Mensagem | Mensagem enviada por um utilizador num chat |

Enumerados: `Estado` (Pendente, Resolvido), `Categoria` (Eletrónicos, Livros, Material_Escrita, Roupa) e `TipoU` (Normal, Gestor).

### Relacionamentos

- Um-para-muitos: Utilizador → Anuncio
- Um-para-muitos: Anuncio → Chat
- Um-para-muitos: Chat → Mensagem
- Muitos-para-muitos: Chat ↔ Utilizador, através da tabela de associação `chat_utilizador`
- Herança: AnuncioPerdido e AnuncioEncontrado herdam de Anuncio

## Estrutura do projeto

```
objetosperdidos/
├── src/main/java
│   ├── com.upt.lp.objetosperdidos/
│   ├── com.upt.lp.objetosperdidos.controller/      # endpoints REST
│   ├── com.upt.lp.objetosperdidos.dto/             # objetos de transferência de dados (pedidos e respostas)
│   ├── com.upt.lp.objetosperdidos.entity/          # entidades JPA
│   ├── com.upt.lp.objetosperdidos.mapper/          # conversão entre entidades e DTOs
│   ├── com.upt.lp.objetosperdidos.repository/      # interfaces Spring Data JPA
│   └── com.upt.lp.objetosperdidos.service/         # regras de negócio
├── src/main/resources/
│   ├── application.example.properties
│   └── application.properties   (local, não versionado)
├── src/test/java
    └── com/upt/lp/objetosperdidos
├── docs/
│   └── openapi.json     # especificação OpenAPI exportada
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

<div align="center"> 
 
## Tecnologias e dependências C2

</div>

### Tecnologias

- Java (versão 21) — linguagem de desenvolvimento
- Maven (versão 3.9.9, integrado no Eclipse) — gestão de dependências e build
- Spring Boot (versão 4.0.9) — framework da API REST
- MySQL (versão 8.0.46) — base de dados relacional

### Principais dependências (pom.xml)

- Spring Data JPA (`spring-boot-starter-data-jpa`) — repositórios e integração com Hibernate/JPA (versão gerida pelo Spring Boot 4.0.9)
- Spring MVC (`spring-boot-starter-webmvc`) — controllers REST e servidor HTTP (versão gerida pelo Spring Boot 4.0.9)
- Bean Validation (`spring-boot-starter-validation`) — validação dos dados de entrada com `@Valid`, `@NotBlank`, `@Email`, etc. (versão gerida pelo Spring Boot 4.0.9)
- SpringDoc OpenAPI (`springdoc-openapi-starter-webmvc-ui`, versão 3.0.3) — documentação OpenAPI e Swagger UI
- MySQL Connector/J (`mysql-connector-j`) — driver JDBC (versão gerida pelo Spring Boot 4.0.9)
- Passay (`passay`, versão 1.6.4) — validação das regras da password
- Apache Commons Validator (`commons-validator`, versão 1.8.0) — validação do formato do email
- jBCrypt (`jbcrypt`, versão 0.4) — hash das passwords com BCrypt
- Testes (scope `test`): `spring-boot-starter-data-jpa-test` e `spring-boot-starter-webmvc-test`


### Ferramentas

- Eclipse IDE — ambiente de desenvolvimento
- Git / GitHub — controlo de versões e colaboração
- MS Planner — gestão do projeto (Product Backlog e estado das tarefas)
- Postman — teste da API REST
- MySQL Workbench — inspeção do esquema, tabelas e registos

## Pré-requisitos

- **Java 21 (JDK)**
- **MySQL 8.0 ou superior**, em execução na porta `3306`, com um utilizador `root` (ou outro) cuja palavra-passe seja configurada no `application.properties`
- **Maven 4.0.0**, ou o Maven Wrapper incluído no projeto (`mvnw`), ou o Eclipse com Maven integrado
- **Git**
- **IDE Java com suporte Maven** (ex.: Eclipse IDE)
- **Postman**, para executar os pedidos da demonstração
- **Browser**, para aceder ao Swagger UI

---

<div align="center"> 
 
## Configuração da base de dados

</div>

Por motivos de segurança, o ficheiro `application.properties` (que contém as credenciais locais do MySQL) está excluído do controlo de versões através do `.gitignore`.

1. Navegar até à pasta `objetosperdidos/src/main/resources/`.
2. Copiar o ficheiro `application.example.properties` e renomear a cópia para `application.properties`.
3. Editar o novo ficheiro e definir a palavra-passe do MySQL:

```properties
spring.application.name=objetosperdidos
spring.datasource.url=jdbc:mysql://localhost:3306/objetosperdidos?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=A-TUA-PALAVRA-PASSE
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
```

> **Warning:** O ficheiro com as credenciais reais está no `.gitignore` e não deve ser enviado para o repositório.

A base de dados `objetosperdidos` é criada automaticamente no primeiro arranque (`createDatabaseIfNotExist=true`), tal como as tabelas (`ddl-auto=update`).

### Criar um utilizador gestor

*(Ajustar conforme a implementação.)* No primeiro arranque é inserida uma conta de gestor por omissão (`gestor@upt.pt`). Alternativamente, o registo através da API cria sempre utilizadores do tipo `NORMAL`; para criar um gestor, registar uma conta normal e alterar o tipo na base de dados:

```sql
UPDATE utilizador SET tipo = 'GESTOR' WHERE email = 'gestor@exemplo.pt';
```

---

<div align="center"> 
 
## Como compilar e executar

</div>

### Pelo Eclipse

1. *File → Import → Maven → Existing Maven Projects* e selecionar a pasta `objetosperdidos`.
2. Aguardar que o Maven descarregue as dependências (se necessário: botão direito no projeto → *Maven → Update Project*).
3. Executar a classe `ObjetosperdidosApplication` com *Run As → Java Application*.
4. A API fica disponível em `http://localhost:8080`.
   
---

<div align="center"> 
 
## Documentação da API (OpenAPI / Swagger)

</div>

Com a aplicação em execução:

- **Swagger UI:** <http://localhost:8080/swagger-ui.html>
- **Especificação OpenAPI (JSON):** <http://localhost:8080/v3/api-docs>

Todos os endpoints estão documentados com descrição, parâmetros de entrada e respostas possíveis.

## Endpoints da API

URL base: `http://localhost:8080/api`

### Utilizadores (`/utilizadores`)

| Método | Endpoint | Descrição | Respostas |
|---|---|---|---|
| GET | `/utilizadores` | Listar todos os utilizadores | 200 |
| GET | `/utilizadores/{id}` | Consultar dados pessoais | 200, 404 |
| POST | `/utilizadores` | Registar utilizador | 201, 400, 409 |
| POST | `/utilizadores/login` | Autenticar utilizador | 200, 400, 401, 403 |
| PUT | `/utilizadores/{id}` | Atualizar dados pessoais | 200, 400, 403, 404, 409 |


### Anúncios (`/anuncios`)

| Método | Endpoint | Descrição | Respostas |
|---|---|---|---|
| GET | `/anuncios?tipo=&categoria=&cor=&titulo=` | Listar e filtrar anúncios pendentes | 200, 400 |
| GET | `/anuncios/{id}` | Obter anúncio por ID | 200, 404 |
| GET | `/anuncios/utilizador/{utilizadorId}` | Listar anúncios de um utilizador | 200, 404 |
| POST | `/anuncios` | Criar anúncio perdido ou encontrado, conforme o campo `tipo` | 201, 400, 403, 404 |
| DELETE | `/anuncios/{id}?utilizadorId=` | Eliminar anúncio logicamente | 204, 403, 404 |

### Chats e mensagens (`/chats`)

| Método | Endpoint | Descrição | Respostas |
|---|---|---|---|
| POST | `/chats/anuncio/{anuncioId}/interessado/{interessadoId}` | Reivindicar anúncio e criar chat | 201, 400, 403, 404, 409 |
| GET | `/chats/{id}` | Obter chat por ID | 200, 404 |
| GET | `/chats/utilizador/{utilizadorId}` | Visualizar os meus chats ativos| 200, 403, 404 |
| GET | `/chats/{chatId}/mensagens?utilizadorId=` | Ler mensagens de um chat | 200, 403, 404 |
| POST | `/chats/{chatId}/mensagens` | Enviar mensagem | 201, 400, 403, 404 |

### Denúncias (`/denuncias`)

| Método | Endpoint | Descrição | Respostas |
|---|---|---|---|
| POST | `/denuncias` | Denunciar o outro participante de um chat | 201, 400, 403, 404, 409 |
| GET | `/denuncias?gestorId=` | Listar todas as denúncias (gestor) | 200, 403, 404 |
| GET | `/denuncias/{id}?gestorId=` | Obter denúncia por ID (gestor) | 200, 403, 404 |
| GET | `/denuncias/pendentes?gestorId=` | Listar denúncias pendentes (gestor) | 200, 403, 404 |
| GET | `/denuncias/chats-pendentes?gestorId=` | Listar chats de utilizadores com 3 ou mais denúncias (gestor) | 200, 403, 404 |
| PATCH | `/denuncias/{id}/resolver?gestorId=&estado=` | Resolver denúncia como `ACEITE` ou `DESCARTADO` (gestor) | 200, 400, 403, 404, 409 |
| PATCH | `/denuncias/utilizadores/{id}/banir?gestorId=` | Banir utilizador diretamente (gestor) | 200, 400, 403, 404, 409 |

### Estatísticas (`/estatisticas`)

| Método | Endpoint | Descrição | Respostas |
|---|---|---|---|
| GET | `/estatisticas?gestorId=&inicio=&fim=` | Indicadores estatísticos. Sem datas, devolve os últimos 30 dias | 200, 400, 403, 404 |

### Regras de negócio implementadas

- Palavra-passe com pelo menos 1 maiúscula e 1 carácter especial, guardada com BCrypt; email único.
- Login bloqueado para contas `BANIDO`.
- Anúncio `ENCONTRADO` exige `localizacao`; `PERDIDO` exige `dataPerda` não futura.
- O dono do anúncio não pode reivindicar o próprio anúncio; um chat só pode ser criado uma vez por interessado.
- Cada utilizador só pode denunciar o mesmo chat uma vez.
- Ao atingir 5 denúncias aceites, o utilizador é banido e os seus anúncios são apagados logicamente.
- Se o dono enviar "Este anuncio ficou resolvido", o anúncio passa a `RESOLVIDO`.

## Testes da API (Postman)

Conforme os critérios da Componente 2, os pedidos a executar na demonstração estão guardados numa coleção do Postman, preparada pela equipa para a apresentação oral. A coleção usa a variável de coleção:

- `baseUrl` = `http://localhost:8080/api`

Os testes cobrem:

- **Casos de sucesso:** `200 OK`, `201 Created` (com header `Location`) e `204 No Content`;
- **Casos de erro e regras de negócio:** `400 Bad Request` (dados inválidos), `401`, `403`, `404 Not Found` (recurso inexistente) e `409 Conflict`;
- **Persistência:** verificação dos dados no MySQL após reinício da aplicação.

## Endpoints da API

URL base: `http://localhost:8080/api`

Todos os elementos da equipa sabem criar e enviar novos pedidos no Postman. Os endpoints podem também ser consultados e testados através do Swagger UI.

---

<div align="center"> 
 
## Gestão do projeto

</div>

- Projeto criado no MS Planner com o nome `LP2627_E3`
- Repositórios GitHub criados por componente, seguindo o formato `LP2627_E3_C1`, `LP2627_E3_C2` e `LP2627_E3_C3`
- Docentes adicionados como colaboradores nos repositórios:
  - pmorais@upt.pt
  - tiago.bastos@upt.pt

## Utilização de IA Generativa

Conforme o guia do projeto, o uso de IA Generativa nas componentes 1 e 2 é permitido apenas como apoio tutorial (esclarecimento de conceitos, orientação, análise de abordagens e identificação de erros), não sendo permitida a resolução integral ou substancial do código da aplicação. Na componente 3, é permitido o uso de IA Generativa para produzir ou corrigir código, mantendo-se a equipa responsável por todo o código entregue.





