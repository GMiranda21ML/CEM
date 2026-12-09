# language: pt

Funcionalidade: Notificação e lembrete de sessão

  Esquema do Cenário: Perfis autorizados enviam notificação manual
    Dado que existe um usuário ativo com o perfil "ALUNO"
    Quando um usuário com o perfil "<perfil>" envia uma notificação manual para o perfil "ALUNO" com o título "Aviso importante" e o texto "Leia com atenção"
    Então uma notificação é criada para cada usuário ativo do perfil "ALUNO"

    Exemplos:
      | perfil        |
      | ADMINISTRADOR |
      | COORDENADOR   |
      | PROFESSOR     |

  Cenário: Aluno sem monitoria não pode enviar notificação manual
    Quando um usuário com o perfil "ALUNO" tenta enviar uma notificação manual
    Então a operação é recusada

  Cenário: Aluno com status de monitor pode enviar notificação manual
    Dado que existe um usuário ativo com o perfil "ALUNO"
    Quando um aluno com status de monitor envia uma notificação manual para o perfil "ALUNO" com o título "Aviso do monitor" e o texto "Confirmem presença"
    Então uma notificação é criada para cada usuário ativo do perfil "ALUNO" do mesmo domínio do remetente

  Esquema do Cenário: Coordenador e professor só alcançam o próprio domínio de e-mail
    Dado que existem usuários ativos do perfil "ALUNO" nos domínios "cesar.school" e "outraescola.edu.br"
    Quando um usuário com o perfil "<perfil>" do domínio "cesar.school" envia uma notificação manual para o perfil "ALUNO" com o título "Aviso" e o texto "Mensagem"
    Então só o usuário do domínio "cesar.school" recebe a notificação

    Exemplos:
      | perfil      |
      | COORDENADOR |
      | PROFESSOR   |

  Cenário: Monitor também só alcança o próprio domínio de e-mail
    Dado que existem usuários ativos do perfil "ALUNO" nos domínios "cesar.school" e "outraescola.edu.br"
    Quando um aluno com status de monitor do domínio "cesar.school" envia uma notificação manual para o perfil "ALUNO" com o título "Aviso" e o texto "Mensagem"
    Então só o usuário do domínio "cesar.school" recebe a notificação

  Cenário: Administrador alcança qualquer domínio de e-mail
    Dado que existem usuários ativos do perfil "ALUNO" nos domínios "cesar.school" e "outraescola.edu.br"
    Quando um usuário com o perfil "ADMINISTRADOR" envia uma notificação manual para o perfil "ALUNO" com o título "Aviso" e o texto "Mensagem"
    Então os usuários dos dois domínios recebem a notificação

  Cenário: Notificação manual para mais de um perfil
    Dado que existe um usuário ativo com o perfil "COORDENADOR"
    E que existe um usuário ativo com o perfil "PROFESSOR"
    Quando um usuário com o perfil "ADMINISTRADOR" envia uma notificação manual para os perfis "COORDENADOR" e "PROFESSOR" com o título "Reunião" e o texto "Amanhã às 10h"
    Então uma notificação é criada para cada usuário ativo dos perfis "COORDENADOR" e "PROFESSOR"

  Cenário: Sessão agendada notifica monitor e alunos participantes
    Dado que uma sessão foi agendada com um monitor e dois alunos participantes
    Quando a notificação automática de agendamento é gerada para essa sessão
    Então o monitor e os dois alunos recebem uma notificação do tipo agendamento

  Cenário: Sessão remarcada notifica monitor e alunos participantes
    Dado que uma sessão existente tem um monitor e dois alunos participantes
    Quando a notificação automática de alteração é gerada para essa sessão
    Então o monitor e os dois alunos recebem uma notificação do tipo alteração

  Cenário: Sessão cancelada notifica monitor e alunos participantes
    Dado que uma sessão existente tem um monitor e dois alunos participantes
    Quando a notificação automática de cancelamento é gerada para essa sessão
    Então o monitor e os dois alunos recebem uma notificação do tipo cancelamento

  Cenário: Lembrete de 24 horas antes do início da sessão
    Dado que uma sessão agendada, não cancelada, começa em 24 horas
    Quando a verificação de lembretes é executada
    Então o monitor e os alunos participantes recebem um lembrete de 24 horas

  Cenário: Lembrete de 1 hora antes do início da sessão
    Dado que uma sessão agendada, não cancelada, começa em 1 hora
    Quando a verificação de lembretes é executada
    Então o monitor e os alunos participantes recebem um lembrete de 1 hora

  Cenário: Lembrete não é duplicado
    Dado que o lembrete de 24 horas de uma sessão já foi enviado
    Quando a verificação de lembretes é executada novamente para essa sessão
    Então nenhum lembrete de 24 horas é enviado de novo para essa sessão

  Cenário: Sessão cancelada não recebe lembrete
    Dado que uma sessão cancelada começaria em 24 horas
    Quando a verificação de lembretes é executada
    Então nenhum lembrete é enviado para essa sessão

  Cenário: Destinatário marca sua notificação como lida
    Dado que um usuário tem uma notificação não lida
    Quando o destinatário marca essa notificação como lida
    Então a notificação passa a constar como lida para esse destinatário

  Cenário: Marcar como lida não afeta outros destinatários
    Dado que dois usuários receberam a mesma notificação automática
    Quando um dos destinatários marca a própria notificação como lida
    Então a notificação do outro destinatário continua não lida

  Cenário: Usuário não marca como lida a notificação de outro destinatário
    Dado que um usuário tem uma notificação não lida
    Quando outro usuário tenta marcar essa notificação como lida
    Então a operação é recusada

  Cenário: Histórico filtrado por não lidas
    Dado que um usuário tem notificações lidas e não lidas
    Quando o usuário consulta o próprio histórico filtrando por não lidas
    Então só as notificações não lidas desse usuário aparecem no resultado

  Cenário: Marcar todas as notificações como lidas
    Dado que um usuário tem notificações lidas e não lidas
    Quando o usuário marca todas as próprias notificações como lidas
    Então todas as notificações desse usuário passam a constar como lidas

  Cenário: Destinatário com preferência de e-mail também recebe a notificação por e-mail
    Dado que existe um usuário ativo com o perfil "ALUNO" com preferência de receber por e-mail
    Quando um usuário com o perfil "ADMINISTRADOR" envia uma notificação manual para o perfil "ALUNO" com o título "Aviso importante" e o texto "Leia com atenção"
    Então o destinatário também recebe um e-mail com o título e o texto da notificação

  Cenário: Destinatário sem a preferência não recebe e-mail
    Dado que existe um usuário ativo com o perfil "ALUNO"
    Quando um usuário com o perfil "ADMINISTRADOR" envia uma notificação manual para o perfil "ALUNO" com o título "Aviso importante" e o texto "Leia com atenção"
    Então nenhum e-mail é enviado

  Cenário: Professor envia notificação manual para os alunos de uma disciplina
    Dado que um professor tem uma disciplina com alunos nas sessões
    Quando o professor envia uma notificação manual por disciplina com o título "Aviso da turma" e o texto "Prova semana que vem"
    Então todos os alunos da disciplina recebem a notificação

  Cenário: Envio manual por disciplina recusa disciplina fora dos grupos do remetente
    Dado que um professor tem uma disciplina com alunos nas sessões
    Quando o professor tenta enviar uma notificação manual por disciplina para uma disciplina que não é sua
    Então a operação é recusada
