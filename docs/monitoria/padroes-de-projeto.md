# Strategy na sugestão de reposição — F009

A geração de horários de reposição usa Strategy para separar o algoritmo de sugestões da coordenação do registro e agendamento de faltas. A refatoração preserva as regras da F009 e os contratos HTTP existentes.

- Contexto: `FaltaServico`, responsável por autenticação, autorização, existência da falta, reposição ativa, bloqueio das agendas, persistência e notificações.
- Contrato da estratégia: `IEstrategiaSugestaoReposicao`, que recebe a falta e a sessão original e devolve sugestões.
- Estratégia concreta: `SugestaoReposicaoPorDisponibilidade`, que executa o algoritmo já utilizado pela aplicação.
- Composição: `SugestaoReposicaoConfiguracao` registra a estratégia concreta e o Spring a injeta pelo contrato no serviço de faltas.

```mermaid
classDiagram
    FaltaServico --> IEstrategiaSugestaoReposicao : delega a geração
    IEstrategiaSugestaoReposicao <|.. SugestaoReposicaoPorDisponibilidade
    class IEstrategiaSugestaoReposicao {
        <<interface>>
        sugerir(falta, sessao)
    }
```

O algoritmo continua consultando a disponibilidade da mesma disciplina e monitor, ordenando por horário inicial e identificador do campus e percorrendo os próximos quatorze dias, a partir de amanhã. Mantém a duração original, exige campus ativo, rejeita conflitos, elimina sugestões repetidas e retorna até três opções, na mesma ordem de antes. O serviço continua conferindo as sugestões novamente ao agendar, depois de bloquear as agendas.

A estratégia pode ser substituída na composição sem alterar o serviço de faltas. Existe somente uma implementação em produção: não foram introduzidos critérios novos de agendamento nem seleção de estratégia pelo usuário. Mural, FAQ e outras funcionalidades não precisam ser modificados para aplicar esse padrão.

Os cenários Cucumber de faltas verificam conflitos, ordem e quantidade das sugestões, duplicidade, campus inativo, duração insuficiente, limite de quatorze dias, recusa de escolha inválida e vínculo da reposição com a falta. Os resultados de referência são verificados antes e depois da extração do algoritmo.
