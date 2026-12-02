# Operações de FAQ, dúvidas e mural

Todas as operações exigem sessão autenticada. Os POST usam o token do cookie `XSRF-TOKEN` no cabeçalho `X-XSRF-TOKEN`. Erros têm o formato `{"mensagem":"..."}`. As pesquisas retornam `{"consulta":{...},"resultado":{"projecoes":[...],"total":1}}` e aceitam `texto`, `indicePagina` e `tamanhoPagina`.

## FAQ — F010

Tela: `/comunicacao/faq/pesquisa`. GET `/backend/comunicacao/faq/pesquisa` pesquisa pergunta e resposta; para alunos e monitores retorna apenas entradas ativas. A coordenação e os professores também veem as inativas e podem executar as operações padrão D5 de inclusão, alteração e exclusão.

POST `/backend/comunicacao/faq/incluir`:
```json
{"identificador":null,"pergunta":"Como participar da monitoria?","resposta":"Consulte as sessões disponíveis.","ativo":true}
```

POST `/backend/comunicacao/faq/1/alterar` usa o mesmo corpo com `"identificador":"1"`; o atributo `ativo` também permite ativar e inativar. POST `/backend/comunicacao/faq/1/excluir` exclui a entrada.

GET `/backend/comunicacao/pergunta/pesquisa` retorna as perguntas do autor; a coordenação e os professores recebem todas. Somente alunos e monitores podem enviar dúvidas por esse fluxo. POST `/backend/comunicacao/pergunta/enviar` recebe `{"texto":"Como confirmar minha presença na sessão?"}`. POST `/backend/comunicacao/pergunta/1/editar` usa o mesmo corpo e exige autoria e situação pendente. POST `/backend/comunicacao/pergunta/1/excluir` tem as mesmas restrições.

POST `/backend/comunicacao/pergunta/1/responder`, permitido à coordenação e aos professores:
```json
{"pergunta":"Como confirmar presença?","resposta":"Acesse Minhas sessões.","ativo":true}
```

A publicação do FAQ e a resposta da dúvida pertencem à mesma transação. A resposta é preservada na dúvida, independentemente da manutenção posterior do FAQ. O autor recebe e-mail. POST `/backend/comunicacao/pergunta/1/descartar` encerra uma pergunta pendente sem publicá-la.

## Mural — F011

Tela: `/comunicacao/aviso/pesquisa`. GET `/backend/comunicacao/aviso/pesquisa` retorna para alunos comuns apenas avisos ativos com validade igual ou posterior à data atual, ordenados pela publicação mais recente. Coordenação, professores e monitores também recebem avisos inativos e expirados para gerenciar sua situação. A página inicial consome essa mesma consulta e exibe apenas avisos ativos e válidos para todos os perfis.

POST `/backend/comunicacao/aviso/publicar`, permitido à coordenação, professores e alunos designados como monitores de sessões:
```json
{"titulo":"Encontro de monitoria","texto":"Encontro no Campus Central.","validade":"2026-12-10"}
```

POST `/backend/comunicacao/aviso/1/alterar` recebe o aviso completo com identificador e data de publicação originais e permite coordenação, professores e monitores, preservando a data de publicação e validando título, texto e validade. POST `/backend/comunicacao/aviso/1/alternar` ativa ou inativa qualquer aviso e permite coordenação, professores e monitores. Avisos não têm exclusão física. A tela usa `aviso.publicar`, respondido pela autenticação, para mostrar o botão de novo aviso, `aviso.alternar` para mostrar o filtro de situação e as ações Ativar/Inativar, e `aviso.alterar` para mostrar a edição do conteúdo. O repositório de aplicação usa a autorização de alternância do serviço de domínio para incluir avisos inativos e expirados na pesquisa dos perfis autorizados.

GET `/backend/autenticacao` inclui `faq`, `pergunta` e `aviso` com as autorizações que orientam o menu. O backend valida as permissões em cada ação.

A situação retornada pela pesquisa considera a validade: avisos expirados recebem `ativo: false`, mesmo em registros legados marcados como ativos. Assim entram no filtro Inativo e oferecem Ativar. A expiração é calculada na consulta, sem tarefa agendada nem alteração em massa do banco. Para reativar um expirado, o mural pede nova validade e envia o aviso com `ativo: true` à operação `alterar`, preservando a publicação original. A operação `alternar` recusa avisos expirados sem renovação da validade.

O menu apresenta Gerenciamento de avisos e a tela usa esse título para professores, monitores e coordenadores, conforme as autorizações `aviso.buscar` e `aviso.alterar`. Alunos comuns consultam o mural na página inicial e não recebem item de avisos no menu.
