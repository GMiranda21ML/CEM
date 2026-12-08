# Decorator no envio de e-mail

O envio de e-mail (convite de coordenador e de professor) usava diretamente um `JavaMailSender`, obrigatório para o backend subir — sem conta Gmail configurada em `application-local.properties`, a aplicação nem iniciava. O Decorator separa o envio de verdade (SMTP) das preocupações adicionais (assinatura, tolerância a falha) e permite trocar a implementação de base sem mexer em quem envia.

- Contrato: `IEnviadorEmailServico` (`dominio-compartilhado`), com um único método `enviar(destinatario, assunto, corpo)`.
- Componentes concretos (sem decoração): `EnviadorEmailSmtp`, que envia de verdade via `JavaMailSender`; `EnviadorEmailConsole`, que só registra o e-mail no log, usado quando não há `spring.mail.host` configurado.
- Decorador abstrato: `EnviadorEmailDecorador`, que guarda o enviador decorado e repassa o envio.
- Decoradores concretos: `EnviadorEmailComAssinatura`, que acrescenta a assinatura do CEM ao corpo; `EnviadorEmailTolerante`, que captura qualquer falha e só registra no log, para que um problema de e-mail não desfaça um cadastro ou um convite.
- Composição: `EmailConfiguracao` monta a cadeia a partir de `spring.mail.host` — com host configurado, usa SMTP; sem host, usa o console — sempre envolvido por `EnviadorEmailComAssinatura` e depois por `EnviadorEmailTolerante`.

```mermaid
classDiagram
    IEnviadorEmailServico <|.. EnviadorEmailSmtp
    IEnviadorEmailServico <|.. EnviadorEmailConsole
    IEnviadorEmailServico <|.. EnviadorEmailDecorador
    EnviadorEmailDecorador <|-- EnviadorEmailComAssinatura
    EnviadorEmailDecorador <|-- EnviadorEmailTolerante
    EnviadorEmailDecorador --> IEnviadorEmailServico : decorado
    class IEnviadorEmailServico {
        <<interface>>
        enviar(destinatario, assunto, corpo)
    }
    EmailConfiguracao ..> EnviadorEmailTolerante : cria
    EmailConfiguracao ..> EnviadorEmailComAssinatura : cria
    EmailConfiguracao ..> EnviadorEmailSmtp : cria (com host)
    EmailConfiguracao ..> EnviadorEmailConsole : cria (sem host)
```

A decisão entre SMTP e console não pode olhar só se existe um bean `JavaMailSender`: o Spring Boot sempre cria um por padrão quando `spring-boot-starter-mail` está no classpath, mesmo sem `spring.mail.host`. Por isso `EmailConfiguracao` decide pela propriedade `spring.mail.host` diretamente, não pela presença do bean.

Verificado manualmente: o backend sobe sem `application-local.properties` e sem a variável de SMTP, e o convite (`POST /backend/acesso/convite/convidar`) aparece no console já com a assinatura do CEM, sem travar nem levantar exceção. Os testes de `EnviadorEmailDecoradorTest` e `EmailConfiguracaoTest` cobrem a assinatura, a tolerância a falha e a escolha entre console e SMTP.
