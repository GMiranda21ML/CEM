import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../../d5';
import type { Papel, ResultadoPesquisa } from '../../acesso/api';

export type TipoNotificacao =
  | 'AGENDAMENTO'
  | 'ALTERACAO'
  | 'CANCELAMENTO'
  | 'RESPOSTA_SESSAO'
  | 'LEMBRETE_24H'
  | 'LEMBRETE_1H'
  | 'MANUAL';

export interface NotificacaoProjecao {
  identificador: string;
  tipo: TipoNotificacao;
  titulo: string;
  texto: string;
  sessaoReferencia: string | null;
  lida: boolean;
  criadaEm: string;
}

export interface GrupoDisciplina {
  disciplina: string;
  quantidadeAlunos: number;
}

export function consultaNotificacoes(apenasNaoLidas: boolean, enviadasPorMim = false) {
  return queryOptions({
    queryKey: ['comunicacao', 'notificacoes', apenasNaoLidas, enviadasPorMim],
    queryFn: () =>
      chamarApi<ResultadoPesquisa<NotificacaoProjecao>>(
        `/backend/comunicacao/notificacao/pesquisa?apenasNaoLidas=${apenasNaoLidas}&enviadasPorMim=${enviadasPorMim}&tamanhoPagina=50`,
      ),
  });
}

export const consultaGruposDeDisciplina = queryOptions({
  queryKey: ['comunicacao', 'notificacoes', 'grupos-disciplina'],
  queryFn: () => chamarApi<GrupoDisciplina[]>('/backend/comunicacao/notificacao/grupos-disciplina'),
});

export function enviarNotificacaoManual(dados: { papeis: Papel[]; titulo: string; texto: string }) {
  return chamarApi('/backend/comunicacao/notificacao/enviar-manual', { method: 'POST', corpo: dados });
}

export function enviarNotificacaoManualPorDisciplina(dados: { disciplina: string; titulo: string; texto: string }) {
  return chamarApi('/backend/comunicacao/notificacao/enviar-manual-por-disciplina', { method: 'POST', corpo: dados });
}

export function marcarNotificacaoComoLida(identificador: string) {
  return chamarApi(`/backend/comunicacao/notificacao/${identificador}/marcar-como-lida`, { method: 'POST' });
}

export function marcarTodasNotificacoesComoLidas() {
  return chamarApi('/backend/comunicacao/notificacao/marcar-todas-como-lidas', { method: 'POST' });
}

export function alterarPreferenciaNotificacaoPorEmail(receberPorEmail: boolean) {
  return chamarApi('/backend/acesso/usuario/alterar-preferencia-notificacao', {
    method: 'POST',
    corpo: { receberPorEmail },
  });
}

export const consultaPreferenciaNotificacao = queryOptions({
  queryKey: ['acesso', 'usuario', 'minha-preferencia-notificacao'],
  queryFn: () => chamarApi<{ receberPorEmail: boolean }>('/backend/acesso/usuario/minha-preferencia-notificacao'),
});
