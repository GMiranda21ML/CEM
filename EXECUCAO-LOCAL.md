# Executar o CEM localmente

Requisitos: Docker com Compose, JDK 25, Maven e Node.js/npm.

## 1. Preparar o MySQL local

O backend usa `localhost:3306`, banco `cem`, usuário `cem` e lê a senha da variável `CEM_DB_PASSWORD`. A senha anteriormente compartilhada deve ser trocada antes de retomar o backend. Para redefinir a senha do usuário local, abra o MySQL com uma conta administradora da máquina:

```bash
sudo env MYSQL_HISTFILE=/dev/null mysql
```

No prompt do MySQL, troque `SENHA_NOVA` por uma senha forte escolhida por você e execute:

```sql
ALTER USER 'cem'@'127.0.0.1' IDENTIFIED BY 'SENHA_NOVA';
EXIT;
```

Digite a senha apenas no seu terminal. Não a coloque no Git nem a envie por mensagem. Se você não tiver acesso administrativo, peça ao responsável que instalou/configurou o MySQL para redefini-la. Não inicie também o Compose se já houver MySQL usando a porta 3306.

Se você ainda não tem MySQL local, pode usar `docker compose up -d --wait banco`; o Compose cria um banco de desenvolvimento e persiste os dados no volume `dados-mysql`. Nesse caso, configure `CEM_DB_PASSWORD` com a senha definida para o usuário do Compose.

## 2. Iniciar o backend

Em outro terminal, na raiz do projeto, compile e instale os módulos necessários:

```bash
mvn -pl ui-backend -am install -DskipTests
```

Antes de iniciar pela primeira vez com o banco vazio, defina uma senha forte nova para o administrador inicial, que deve ser diferente da senha que você colou na conversa. No terminal do backend, você pode digitá-la sem gravá-la no histórico:

```bash
read -rsp "Senha nova do MySQL local: " CEM_DB_PASSWORD; echo; export CEM_DB_PASSWORD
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

O administrador inicial é criado automaticamente quando o banco ainda não tem essa conta, usando o e-mail configurado em `CEM_ADMIN_EMAIL` (ou o padrão do projeto) e a senha que você digitou em `CEM_ADMIN_PASSWORD`. Se a conta já existir no banco, o inicializador não troca a senha existente; nesse caso, use a recuperação de acesso disponível na aplicação ou peça ao responsável local para redefini-la. O backend ficará disponível em `http://localhost:8080`.

## 3. Iniciar o frontend

Em outro terminal:

```bash
cd ui-frontend/src/main/react
npm install
npm start
```

Abra `http://localhost:4200`. O Vite encaminha as chamadas `/backend` para o backend em `localhost:8080`.

Para parar o banco, execute `docker compose down`. Os dados são mantidos. Para apagar também os dados do banco, execute `docker compose down -v`.
