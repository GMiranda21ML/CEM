# language: pt

Funcionalidade: Banco de materiais por sessão

  Esquema do Cenário: Quem gerencia a sessão anexa material
    Dado uma sessão não cancelada com monitor, professor e um aluno participante
    Quando "<papel>" anexa um material com o título "Slides da aula" e o link "https://drive.google.com/slides"
    Então o material é anexado à sessão

    Exemplos:
      | papel     |
      | monitor   |
      | professor |

  Cenário: Aluno participante não anexa material
    Dado uma sessão não cancelada com monitor, professor e um aluno participante
    Quando o aluno participante tenta anexar um material
    Então a operação é recusada

  Cenário: Sessão cancelada não recebe material novo
    Dado uma sessão cancelada com monitor, professor e um aluno participante
    Quando o monitor tenta anexar um material nessa sessão
    Então a operação é recusada

  Cenário: Link inválido é recusado
    Dado uma sessão não cancelada com monitor, professor e um aluno participante
    Quando o monitor tenta anexar um material com o link "não é um link"
    Então a operação é recusada

  Cenário: Título vazio é recusado
    Dado uma sessão não cancelada com monitor, professor e um aluno participante
    Quando o monitor tenta anexar um material com o título vazio
    Então a operação é recusada

  Esquema do Cenário: Quem gerencia a sessão edita material
    Dado um material anexado por "<papel>" a uma sessão não cancelada
    Quando "<papel>" edita o material para o título "Slides atualizados" e o link "https://drive.google.com/novo"
    Então o material é atualizado preservando a sessão e o autor

    Exemplos:
      | papel     |
      | monitor   |
      | professor |

  Cenário: Aluno participante não edita material
    Dado um material anexado por "monitor" a uma sessão não cancelada
    Quando o aluno participante tenta editar o material
    Então a operação é recusada

  Esquema do Cenário: Quem gerencia a sessão remove material
    Dado um material anexado por "<papel>" a uma sessão não cancelada
    Quando "<papel>" remove o material
    Então o material é removido

    Exemplos:
      | papel     |
      | monitor   |
      | professor |

  Cenário: Aluno participante não remove material
    Dado um material anexado por "monitor" a uma sessão não cancelada
    Quando o aluno participante tenta remover o material
    Então a operação é recusada

  Cenário: Aluno participante consulta os materiais da sessão
    Dado um material anexado por "monitor" a uma sessão não cancelada
    Quando o aluno participante consulta os materiais dessa sessão
    Então o material aparece no resultado

  Cenário: Quem não participa nem gerencia não consulta os materiais
    Dado um material anexado por "monitor" a uma sessão não cancelada
    Quando uma pessoa estranha à sessão tenta consultar os materiais dessa sessão
    Então a operação é recusada
