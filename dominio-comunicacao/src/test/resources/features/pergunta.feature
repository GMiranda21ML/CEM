# language: pt
Funcionalidade: pergunta

  Contexto:
    Dado o ambiente de pergunta preparado

  Cenário: Autor mantém sua pergunta pendente
    Quando edito minha pergunta enquanto está pendente
    Então a nova pergunta é preservada

  Cenário: Limite mínimo da dúvida
    Quando envio uma dúvida com apenas dois caracteres
    Então a dúvida curta é recusada

  Cenário: Professor não envia dúvidas pelo fluxo dos alunos
    Quando um professor tenta enviar uma dúvida
    Então o envio pelo professor é recusado

  Cenário: Professor responde dúvida de aluno
    Quando um professor responde uma pergunta pendente de outro autor
    Então a pergunta é respondida e publicada no FAQ

  Cenário: Resposta definitiva preservada
    Quando respondo uma pergunta e tento tratá-la novamente
    Então a primeira resposta permanece e as novas alterações são recusadas

  Cenário: Descarte de dúvida pendente
    Quando descarto uma dúvida e tento respondê-la depois
    Então a dúvida permanece descartada
