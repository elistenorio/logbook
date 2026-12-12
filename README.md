# Logbook

Logbook pessoal de treino: registro de musculação e cardio, progressão de carga, peso e medidas corporais.

## Stack

Java 21 · Spring Boot · Thymeleaf · HTMX · PostgreSQL · Flyway

## Como rodar no PC

1. Copie o `.env.example` para `.env` e preencha os valores.
2. Com o Docker aberto, rode `./mvnw spring-boot:run`. O Spring sobe o PostgreSQL do `compose.yaml` sozinho.
3. Abra `http://localhost:8080`.

## Publicação

O app roda no **Render** (plano grátis, com Docker) e o banco fica no **Neon** (plano grátis). Os dois ficam na mesma região, no leste dos EUA, para o app e o banco ficarem perto um do outro.

O plano grátis do Render desliga o app depois de 15 minutos sem acesso. A primeira abertura depois disso demora alguns minutos; depois, o app responde rápido.

### 1. Banco no Neon

1. Crie uma conta em [neon.com](https://neon.com) e um projeto chamado `logbook`.
2. Escolha a região **AWS US East 1 (N. Virginia)** e a versão do Postgres **18** (a mesma do `compose.yaml`).
3. Em **Connect**, desligue a opção **Connection pooling** e copie o endereço de conexão. Ele tem este formato:

   ```
   postgresql://USUARIO:SENHA@ep-xxxx.us-east-1.aws.neon.tech/neondb?sslmode=require
   ```

4. Guarde esse endereço no `.env` do PC, na variável `NEON_URL`. Ele é usado para copiar os dados e fazer backup.

### 2. Copiar os dados do PC para o Neon

Faça isso **antes** de criar o serviço no Render, com o banco do Neon ainda vazio. Com o Docker aberto, na pasta do projeto:

```
docker compose up -d postgres
docker compose exec -T postgres sh -c 'pg_dump -U "$POSTGRES_USER" -d "$POSTGRES_DB" --no-owner --no-privileges -Fc -f /tmp/logbook.dump'
docker compose exec -T postgres pg_restore --no-owner --no-privileges -d "COLE_AQUI_A_NEON_URL" /tmp/logbook.dump
```

As tabelas, os dados e o histórico do Flyway vão juntos, então o app no Render já encontra o banco pronto.

### 3. Serviço no Render

1. Crie uma conta em [render.com](https://render.com) entrando com o GitHub.
2. Clique em **New → Web Service** e escolha o repositório `logbook`.
3. Preencha:
   - **Language:** Docker
   - **Branch:** `main`
   - **Region:** Virginia (US East)
   - **Instance Type:** Free
4. Em **Environment Variables**, adicione:

   | Variável | Valor |
   | :--- | :--- |
   | `DB_URL` | `jdbc:postgresql://ep-xxxx.us-east-1.aws.neon.tech/neondb?sslmode=require` (o endereço do Neon com `jdbc:` na frente, sem usuário e senha) |
   | `DB_USUARIO` | o usuário do endereço do Neon |
   | `DB_SENHA` | a senha do endereço do Neon |
   | `LOGBOOK_USUARIO` | o seu usuário do app |
   | `LOGBOOK_SENHA` | a sua senha do app |
   | `LOGBOOK_CHAVE_LEMBRAR` | um texto aleatório e longo, usado no "manter conectado" |

   Não precisa criar a `PORT` nem a `SPRING_PROFILES_ACTIVE`: o Render já define a porta, e o `Dockerfile` já liga o perfil `prod`.

5. Em **Advanced**:
   - **Health Check Path:** `/actuator/health`
   - **Auto-Deploy:** After CI Checks Pass
6. Clique em **Deploy Web Service**. O primeiro deploy leva alguns minutos. No fim, o app fica em `https://NOME-DO-SERVICO.onrender.com`.

Daí em diante, cada merge na `main` com o CI verde publica sozinho, e o Flyway roda as migrations novas quando o app sobe.

### 4. Atalho no celular

Abra o endereço do app no celular e use **Adicionar à tela inicial** (no Safari, pelo botão de compartilhar; no Chrome, pelo menu ⋮). O atalho abre o app em tela cheia, com o ícone do Logbook.

### Backup

O plano grátis do Neon guarda pouco histórico. De vez em quando, faça uma cópia do banco para o PC:

```
docker compose up -d postgres
docker compose exec -T postgres pg_dump --no-owner --no-privileges -Fc -f /tmp/backup.dump "COLE_AQUI_A_NEON_URL"
docker compose cp postgres:/tmp/backup.dump ./logbook-backup.dump
```

Guarde o arquivo fora do repositório. Para restaurar num banco vazio, use o `pg_restore` como no passo 2.
