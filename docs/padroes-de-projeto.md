# Padrões de projeto do CEM

Este documento reúne os padrões aplicados ao sistema. As seções podem ser ampliadas pelos
integrantes responsáveis pelos demais padrões do grupo.

## Observer no ciclo de vida de sessões — Clarissa

O `SessaoServico` publica eventos depois que a alteração da sessão é persistida. Ele não conhece
os detalhes de e-mail ou de notificação interna: cada `ISessaoObservador` reage apenas aos eventos
que lhe interessam. Isso mantém as integrações fora do serviço de domínio e permite registrar ou
remover observadores sem alterar as operações de sessão.

`EmailSessaoObservador` preserva os e-mails enviados ao registrar a sessão, incluir aluno e remarcar.
Ele mantém o tratamento de falhas de SMTP para que um e-mail indisponível não desfaça a operação.
`NotificacaoSessaoObservador` encaminha registro, inclusão, resposta, remarcação e cancelamento ao
contrato de notificações do subdomínio de comunicação.

```mermaid
classDiagram
    SessaoServico --> ISessaoObservador : publica eventos
    ISessaoObservador <|.. EmailSessaoObservador
    ISessaoObservador <|.. NotificacaoSessaoObservador
    EmailSessaoObservador --> IEnviadorEmailServico
    EmailSessaoObservador --> IUsuarioRepositorio
    NotificacaoSessaoObservador --> INotificacaoSessaoServico
    class ISessaoObservador {
        <<interface>>
        sessaoRegistrada(sessao)
        alunoIncluido(sessao, aluno)
        respostaRecebida(sessao, resposta)
        sessaoRemarcada(sessao)
        sessaoCancelada(sessao)
    }
```

Na composição Spring, `SessaoObservadorConfiguracao` fornece os observadores; o construtor do
serviço recebe a coleção e oferece `adicionarObservador` e `removerObservador` para extensões em
tempo de execução. O cenário de cancelamento em `sessao.feature` registra um observador adicional
e confirma que ele recebe o evento.
