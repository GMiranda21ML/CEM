# Iterator na classificação de candidatos — F006

A aprovação de monitores usa Iterator para percorrer as candidaturas de uma seleção na ordem de classificação, sem que o `CandidaturaServico` precise saber como essa ordem é calculada.

- Agregado iterável: `ClassificacaoCandidaturas` (`dominio-monitoria`, pacote `candidatura`), que recebe as candidaturas de uma seleção, deixa de fora as canceladas e implementa `Iterable<Candidatura>`.
- Iterador concreto: `IteradorClassificacao`, classe interna que implementa `Iterator<Candidatura>`. A cada `next()` ele devolve a candidatura mais bem classificada entre as que ainda não foram visitadas: maior resultado final, depois maior CR, depois inscrição mais antiga (`Candidatura.comparadorClassificacao()`).
- Uso: `ClassificacaoCandidaturas.existePendenteAFrente(candidatura)` percorre a classificação com `for (var atual : this)` e para ao chegar na candidatura informada. Se antes dela aparecer uma candidatura pendente já entrevistada, o professor está aprovando fora da ordem.
- Cliente: `CandidaturaServico.aprovar` usa esse resultado para registrar a ressalva "fora da ordem de classificação" no motivo da aprovação.

```mermaid
classDiagram
    Iterable <|.. ClassificacaoCandidaturas
    Iterator <|.. IteradorClassificacao
    ClassificacaoCandidaturas *-- IteradorClassificacao : cria
    CandidaturaServico --> ClassificacaoCandidaturas : percorre
    class ClassificacaoCandidaturas {
        iterator() Iterator~Candidatura~
        existePendenteAFrente(candidatura) boolean
    }
    class IteradorClassificacao {
        hasNext() boolean
        next() Candidatura
    }
```

O CR mínimo, o patamar mínimo e a ordem de classificação são indicativos (RN001, RN003 e RN004 da F006): o professor pode aprovar qualquer candidato entrevistado até preencher as vagas, e o motivo da aprovação registra cada ressalva ("CR abaixo do mínimo", "abaixo do patamar mínimo", "fora da ordem de classificação").

Testes em `candidatura.feature`: o cenário "Classificação percorre os candidatos por resultado, CR e data de inscrição" confere a ordem do iterador com empate de resultado e de CR, e os cenários de aprovação com ressalva conferem o uso na aprovação.
