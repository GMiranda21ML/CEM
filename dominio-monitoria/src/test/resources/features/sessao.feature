# language: pt
Funcionalidade: Agenda e registro de sessões
  Contexto:
    Dado um aluno e uma sessão sob sua monitoria

  @F009 @RN008
  Cenário: Professor consulta a agenda para registrar faltas
    Quando o professor consulta as autorizações de pesquisa de sessões
    Então a pesquisa é permitida sem liberar gestão nem acesso a sessões de outro professor

  @F009 @RN007
  Cenário: Cadastro de sessão reservado à coordenação
    Quando o aluno tenta cadastrar uma sessão
    Então o cadastro da sessão é recusado

  @F009 @RN007
  Cenário: Cancelamento pelo monitor
    Quando o monitor cancela sua sessão
    Então a sessão permanece cadastrada e cancelada

  @F008 @RN001
  Cenário: Observador extra recebe cancelamento da sessão
    Quando um observador extra acompanha o cancelamento da sessão
    Então o observador extra recebe o evento de cancelamento

  @F008 @RN001
  Cenário: Monitor cria a própria sessão
    Quando o monitor registra uma nova sessão
    Então a sessão é cadastrada com participantes sem resposta

  @F008 @RN001
  Cenário: Aluno sem candidatura aprovada não registra sessão
    Quando um aluno sem candidatura aprovada tenta registrar uma sessão
    Então o cadastro da sessão é recusado

  @F008 @RN003
  Cenário: Aluno de outro curso não pode ser convidado para a sessão
    Quando um aluno de outro curso tenta registrar uma sessão
    Então o aluno não é incluído na sessão

  @F008 @RN001
  Cenário: Coordenador gerencia convidados e remarcação
    Quando o coordenador inclui aluno e remarca a sessão
    Então o aluno é incluído e o novo horário é aplicado

  @F008 @RN004
  Cenário: Aluno incluído recebe convite sem resposta
    Quando o monitor inclui um aluno elegível na sessão
    Então o aluno fica sem resposta e recebe uma notificação

  @F008 @RN005
  Cenário: Aluno confirma presença antes da sessão
    Quando o aluno confirma participação antes do início
    Então a resposta fica como participação confirmada

  @F008 @RN005
  Cenário: Aluno não pode responder depois do início
    Quando o aluno tenta responder depois do início
    Então a resposta é recusada

  @F008 @RN006
  Cenário: Remarcação preserva duração e reinicia confirmações
    Quando o monitor remarca a sessão para uma sugestão de aluno
    Então o novo horário mantém a duração e as respostas voltam para sem resposta

  @F008 @RN006
  Cenário: Monitor remarca a sessão para outro horário
    Quando o monitor remarca a sessão para outro horário
    Então o novo horário mantém a duração e as respostas voltam para sem resposta

  @F008 @RN003
  Cenário: Remarcação com conflito é recusada
    Quando o monitor remarca a sessão para um horário conflitante
    Então a remarcação é recusada
