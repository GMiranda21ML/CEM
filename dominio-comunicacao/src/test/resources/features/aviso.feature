# language: pt
Funcionalidade: aviso

  Contexto:
    Dado o ambiente de aviso preparado

  Esquema do Cenário: Exclusão definitiva pelos perfis autorizados
    Quando excluo um aviso como "<perfil>"
    Então o aviso é excluído do repositório

    Exemplos:
      | perfil      |
      | COORDENADOR |
      | PROFESSOR   |
      | MONITOR     |

  Cenário: Aluno comum não exclui avisos
    Quando um aluno tenta excluir um aviso
    Então a exclusão sem autorização é recusada

  Cenário: Título limitado a cem caracteres
    Quando publico um aviso com título de 101 caracteres
    Então o aviso com título longo é recusado

  Cenário: Aluno sem monitoria não publica
    Quando um aluno tenta publicar um aviso
    Então a publicação sem autorização é recusada

  Esquema do Cenário: Publicação pelos perfis autorizados
    Quando publico um aviso como "<perfil>"
    Então o aviso é publicado

    Exemplos:
      | perfil      |
      | COORDENADOR |
      | PROFESSOR   |
      | MONITOR     |

  Cenário: Monitor recebe permissão de gerenciar avisos
    Quando consulto as permissões do mural como monitor
    Então posso publicar, editar e alternar avisos

  @F011 @RN005
  Esquema do Cenário: Edição pelos perfis autorizados
    Quando edito um aviso como "<perfil>"
    Então o conteúdo é atualizado preservando a data de publicação

    Exemplos:
      | perfil      |
      | COORDENADOR |
      | PROFESSOR   |
      | MONITOR     |

  @F011 @RN005
  Cenário: Aluno comum não edita aviso
    Quando um aluno tenta editar um aviso
    Então a edição sem autorização é recusada

  @F011 @RN006
  Esquema do Cenário: Alternância de avisos pelos perfis autorizados
    Quando inativo e reativo um aviso como "<perfil>"
    Então a situação é alternada preservando o conteúdo e a publicação

    Exemplos:
      | perfil      |
      | COORDENADOR |
      | PROFESSOR   |
      | MONITOR     |

  @F011 @RN006
  Cenário: Aluno comum não altera a situação de aviso
    Quando um aluno tenta inativar um aviso
    Então a alternância sem autorização é recusada

  Cenário: Validade anterior à publicação
    Quando publico um aviso com validade de ontem
    Então a validade passada é recusada

  Cenário: Aviso visível no último dia
    Quando consulto um aviso no último dia e no dia seguinte
    Então o aviso só é exibido até o último dia de validade

  @F011 @RN006
  Cenário: Aviso expirado exige nova validade para reativação
    Quando tento alternar um aviso expirado sem renovar a validade
    Então a reativação é recusada sem alterar o aviso

  @F011 @RN006
  Cenário: Reativação de aviso expirado com nova validade
    Quando reativo um aviso expirado informando nova validade
    Então o aviso volta a ser visível preservando a publicação
