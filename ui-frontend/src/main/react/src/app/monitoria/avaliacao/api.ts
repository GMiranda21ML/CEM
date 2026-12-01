import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../../d5';

type Perfil = 'ALUNO' | 'MONITOR';

export interface Avaliacao {
  identificador: string;
  sessao: string;
  disciplina?: string | null;
  autorNome: string;
  perfil: Perfil;
  nota: number;
  comentario: string | null;
  registradaEm: string;
}

interface Resultado<T> {
  projecoes: T[];
  total: number;
}

interface SessaoPendente {
  sessao: string;
  realizadaEm: string;
  perfil: Perfil;
  disciplina: string;
}

interface Painel {
  pendentes: SessaoPendente[];
  avaliadas: Resultado<Avaliacao>;
}

interface AvaliacoesDaSessao {
  avaliacoes: Resultado<Avaliacao>;
  media: number;
  prazoAberto: boolean;
  minhaAvaliacao: Avaliacao | null;
}

export const TAMANHO_PAGINA_AVALIACAO = 10;
const caminhoAvaliacao = '/backend/monitoria/avaliacao';

const paginacao = (pagina: number) =>
  `ordenacao=REGISTRADA_EM&descendente=true&indicePagina=${pagina}&tamanhoPagina=${TAMANHO_PAGINA_AVALIACAO}`;

export const consultaPainelAvaliacoes = (pagina = 0) =>
  queryOptions({
    queryKey: ['funcionalidades', 'monitoria', 'avaliacao', 'painel', pagina],
    queryFn: () => chamarApi<Painel>(`${caminhoAvaliacao}/painel?${paginacao(pagina)}`),
  });

export const consultaAvaliacoesDaSessao = (sessao: string, pagina = 0) =>
  queryOptions({
    queryKey: ['funcionalidades', 'monitoria', 'avaliacao', 'sessao', sessao, pagina],
    queryFn: () =>
      chamarApi<AvaliacoesDaSessao>(
        `${caminhoAvaliacao}/sessao/${encodeURIComponent(sessao)}?${paginacao(pagina)}`,
      ),
  });
