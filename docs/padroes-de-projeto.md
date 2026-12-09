# Padrões de projeto do CEM

Este documento reúne os padrões aplicados ao sistema. As seções podem ser ampliadas pelos
integrantes responsáveis pelos demais padrões do grupo.

## Template Method na elegibilidade de certificados — Augusto

`RegraElegibilidadeCertificado` fixa no método final `verificar` o algoritmo de elegibilidade:
medir a evidência, obter o mínimo exigido, comparar os valores e recusar a emissão com a mensagem
da regra concreta. Assim, `CertificadoServico` não decide mais o critério com uma condicional;
ele seleciona a regra pelo tipo do certificado e executa o mesmo fluxo para aluno e monitor.

`RegraElegibilidadeAluno` mede `quantidadeSessoes` e exige pelo menos cinco presenças válidas.
`RegraElegibilidadeMonitor` mede `cargaHorariaMinutos` e exige pelo menos um minuto ministrado,
o que representa a existência de atuação efetiva em uma sessão realizada. Esses critérios
preservam as regras RN001 e RN002 da F014 e os cenários BDD existentes.

```mermaid
classDiagram
    CertificadoServico --> RegraElegibilidadeCertificado : para(tipo).verificar(evidencia)
    RegraElegibilidadeCertificado <|-- RegraElegibilidadeAluno
    RegraElegibilidadeCertificado <|-- RegraElegibilidadeMonitor
    class RegraElegibilidadeCertificado {
        <<abstract>>
        +verificar(evidencia) final
        #medir(evidencia)*
        #minimoExigido()*
        #mensagemInelegivel()*
    }
    class RegraElegibilidadeAluno {
        #medir(evidencia) quantidadeSessoes
        #minimoExigido() 5
    }
    class RegraElegibilidadeMonitor {
        #medir(evidencia) cargaHorariaMinutos
        #minimoExigido() 1
    }
```

Novos critérios podem ser acrescentados como subclasses sem mudar a sequência de validação. A
fábrica `para(tipo)` concentra apenas a escolha da implementação correspondente ao tipo.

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
