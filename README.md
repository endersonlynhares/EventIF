# EventIF

Sistema de gestão de eventos acadêmicos do IFCE Campus Maracanaú. Visitantes consultam o catálogo, participantes se inscrevem em atividades, organizadores gerenciam seus eventos e registram presença, e o administrador gerencia categorias e perfis.

**Integrantes** — Enderson Aguiar Rodrigues Linhares e Erivando de Castro Batista

**Vídeo da entrega** — [https://youtu.be/JdhyIHcpGuA](https://youtu.be/JdhyIHcpGuA)

## Executar

Instale o Docker Engine com o plugin Docker Compose v2 ou use o Docker Desktop. O Dockerfile compila com Maven 3.9.16 e Java 21, e o Compose sobe a aplicação e o PostgreSQL 17. Java, Maven e PostgreSQL só precisam ser instalados na máquina para a execução manual.

Na raiz do projeto, execute:

```sh
docker compose up --build
```

Acesse [EventIF](http://localhost:8080). O Flyway cria o esquema e os perfis de referência. Na primeira subida, a aplicação usa JPA para gravar usuários, categorias, eventos e atividades de demonstração. O Hibernate persiste os vínculos de perfil pelo `@ManyToMany`. Para parar a aplicação e preservar os dados, execute `docker compose down`.

### Contas de demonstração

| Perfil | E-mail | Senha |
| --- | --- | --- |
| Participante | `participante@eventif.local` | `Participante123!` |
| Organizador | `organizador@eventif.local` | `Organizador123!` |
| Administrador | `admin@eventif.local` | `AdminEventif123!` |

### O que é possível fazer

| Acesso | Funcionalidades |
| --- | --- |
| Público | Ver os eventos publicados, filtrar por categoria, navegar pelas páginas do catálogo e consultar a programação e as vagas de cada atividade. |
| Participante | Criar conta, inscrever-se, consultar a situação e cancelar inscrições antes do início da atividade. Depois que o evento é encerrado, pode emitir o certificado referente às atividades em que teve presença registrada. |
| Organizador | Criar eventos em rascunho, gerenciar as atividades dos próprios eventos, publicar, encerrar e registrar presença. |
| Administrador | Cadastrar, editar e excluir categorias sem eventos vinculados, listar usuários e conceder ou retirar o perfil de organizador. |

### Configuração

Copie `.env.example` para `.env` caso precise sobrescrever os valores do Compose.

| Variável | Padrão | Uso |
| --- | --- | --- |
| `EVENTIF_BIND_ADDRESS` | `127.0.0.1` | Endereço local do serviço web |
| `EVENTIF_PORT` | `8080` | Porta web no host |
| `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD` | `eventif`, `eventif`, `eventif-local` | Banco e credenciais locais |
| `EVENTIF_TIME_ZONE` | `America/Fortaleza` | Fuso dos horários de atividades e inscrições |
| `EVENTIF_DEMO_ENABLED` | `true` | Cria as contas e os eventos de exemplo na base nova |
| `EVENTIF_ADMIN_EMAIL` | `admin@eventif.local` | E-mail do administrador inicial |
| `EVENTIF_ADMIN_PASSWORD` | vazia | Senha inicial informada em base nova quando a demonstração está desativada |

Para usar uma base nova sem os exemplos, defina `EVENTIF_DEMO_ENABLED=false`, forneça credenciais próprias do banco e configure `EVENTIF_ADMIN_EMAIL` e `EVENTIF_ADMIN_PASSWORD`. A senha inicial do administrador deve ter entre 8 e 72 bytes.

### Executar diretamente com Maven

Com JDK 21, Maven 3.9+ e PostgreSQL 17 instalado, crie o banco e o usuário no `psql` como administrador do PostgreSQL.

```sql
CREATE ROLE eventif LOGIN PASSWORD 'eventif-local';
CREATE DATABASE eventif OWNER eventif;
```

```sh
mvn spring-boot:run
```

Se usar outro endereço ou credenciais, configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`. A URL padrão é `jdbc:postgresql://localhost:5432/eventif`.

## Estrutura

O monólito usa Java 21, Spring Boot 3, Spring MVC, Thymeleaf, Bootstrap, Spring Data JPA, Hibernate, Spring Security e PostgreSQL. O fluxo exigido pelo RT01 é `controller → service → repository`. Os controllers tratam as requisições e os formulários. As regras de negócio ficam nos serviços, que acessam os dados pelos repositórios.

| Pacote ou diretório | Responsabilidade |
| --- | --- |
| `controller` | Rotas Spring MVC, tratamento dos formulários e respostas Thymeleaf |
| `service` | Regras de negócio, transações e autenticação |
| `repository` | Persistência com Spring Data JPA, consultas derivadas e JPQL |
| `repository.projection` | Interfaces que representam os resultados parciais das consultas |
| `model` | Entidades JPA e enums |
| `dto` | Dados dos formulários e dados preparados pelos serviços para as telas |
| `exception` | Erros de negócio tratados pelas telas |
| `config` | Configuração de segurança e carga inicial |
| `src/main/resources/templates` | Páginas e fragmentos Thymeleaf |
| `src/main/resources/db/migration` | Esquema e índices gerenciados pelo Flyway |

A verificação de sobreposição ao reagendar uma atividade usa JPQL. O serviço limita a consulta ao primeiro conflito encontrado. O script de diagnóstico inclui o SQL equivalente para conferir esse plano no PostgreSQL.

Um usuário pode acumular perfis por meio da relação `@ManyToMany` com `Perfil`. Cada evento tem uma categoria e um organizador. As inscrições vinculam o participante à atividade e registram o status e a presença. O Spring Security protege as rotas por papel, e os serviços verificam se o evento ou a inscrição pertence ao usuário autenticado.

## Extras

- Lista de espera por ordem de entrada. Quando há vaga em atividade de evento publicado por cancelamento ou aumento da capacidade, a fila avança automaticamente.
- Inscrições em horários sobrepostos são bloqueadas. Atividades consecutivas podem compartilhar o horário em que uma termina e a outra começa.
- Certificado imprimível e download em PDF pelo OpenHTMLToPDF.
- Testes JUnit de regras de negócio. Execute `mvn test` com Java 21.
