# Raízes do Nordeste API

API back-end multicanal desenvolvida em **Java 21**, **Spring Boot** e **PostgreSQL**, seguindo arquitetura em camadas (`api`, `application`, `domain`, `infrastructure`).

## Pré-requisitos
- JDK 21
- PostgreSQL rodando localmente
- Maven Wrapper (`./mvnw`)

## Configuração local
1. Copie `.env.example` para `.env` e ajuste as credenciais do banco.
2. Crie o banco `raizes_do_nordeste` no PostgreSQL.
3. Carregue as variáveis de ambiente e execute a aplicação:

```bash
set -a && source .env && set +a
./mvnw spring-boot:run
