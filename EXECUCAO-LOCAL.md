# Executar o CEM localmente

Requisitos: Docker com Compose, JDK 25, Maven e Node.js/npm.

## 1. Preparar o MySQL local

O projeto já está configurado para `localhost:3306`, banco `cem`, usuário `cem` e senha `cem`. Se você já tem MySQL rodando localmente, não inicie também o Compose na mesma porta. Abra um terminal e rode `sudo mysql`; no prompt `mysql>`, execute:

```sql
CREATE DATABASE IF NOT EXISTS cem;
CREATE USER IF NOT EXISTS 'cem'@'localhost' IDENTIFIED BY 'cem';
ALTER USER 'cem'@'localhost' IDENTIFIED BY 'cem';
GRANT ALL PRIVILEGES ON cem.* TO 'cem'@'localhost';
CREATE USER IF NOT EXISTS 'cem'@'127.0.0.1' IDENTIFIED BY 'cem';
ALTER USER 'cem'@'127.0.0.1' IDENTIFIED BY 'cem';
GRANT ALL PRIVILEGES ON cem.* TO 'cem'@'127.0.0.1';
EXIT;
```

Isso configura somente o usuário local e o banco da aplicação. Se `sudo mysql` não abrir o prompt, tente `mysql -u root -p` e informe a senha administrativa do MySQL local (não a envie aqui). Para conferir, rode `mysql --protocol=TCP -h 127.0.0.1 -u cem -p cem` e informe a senha local `cem`. Se você ainda não tem um MySQL local, pode usar `docker compose up -d --wait banco`; o Compose cria o banco e o usuário e persiste os dados no volume `dados-mysql`.

## 2. Iniciar o backend

Em outro terminal, na raiz do projeto, compile e instale os módulos necessários:

```bash
mvn -pl ui-backend -am install -DskipTests
```

Antes de iniciar pela primeira vez com o banco vazio, defina uma senha forte nova para o administrador inicial, que deve ser diferente da senha que você colou na conversa. No terminal do backend, você pode digitá-la sem gravá-la no histórico:

```bash
read -rsp "Nova senha do administrador: " CEM_ADMIN_PASSWORD; echo; export CEM_ADMIN_PASSWORD
```

Para testar envio de convites por e-mail, primeiro revogue a senha de app que foi exposta e gere uma nova no Google. Informe a nova credencial no terminal (opcional para abrir a aplicação; necessária para enviar e-mails):

```bash
read -rp "Conta Gmail: " CEM_SMTP_USERNAME; export CEM_SMTP_USERNAME
read -rsp "Nova senha de app do Gmail: " CEM_SMTP_PASSWORD; echo; export CEM_SMTP_PASSWORD
```

Depois inicie o Spring Boot apontando diretamente para o módulo do backend:

```bash
mvn -f ui-backend/pom.xml spring-boot:run
```

O administrador inicial é criado automaticamente quando o banco ainda não tem essa conta, usando o e-mail configurado em `CEM_ADMIN_EMAIL` (ou o padrão do projeto) e a senha que você digitou em `CEM_ADMIN_PASSWORD`. Se a conta já existir no banco, o inicializador não troca a senha existente. O comando anterior selecionava também o POM raiz (`cem-pai`) para o objetivo `spring-boot:run`. Como ele é um agregador e não tem classe principal, o Maven falhava antes de iniciar o backend. O backend ficará disponível em `http://localhost:8080`.

## 3. Iniciar o frontend

Em outro terminal:

```bash
cd ui-frontend/src/main/react
npm install
npm start
```

Abra `http://localhost:4200`. O Vite encaminha as chamadas `/backend` para o backend em `localhost:8080`.

Para parar o banco, execute `docker compose down`. Os dados são mantidos. Para apagar também os dados do banco, execute `docker compose down -v`.
