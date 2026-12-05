import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../../d5';
import type { Papel, ResultadoPesquisa } from '../../acesso/api';

export type TipoNotificacao =
  | 'AGENDAMENTO'
  | 'ALTERACAO'
  | 'CANCELAMENTO'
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

export function consultaNotificacoes(apenasNaoLidas: boolean) {
  return queryOptions({
    queryKey: ['comunicacao', 'notificacoes', apenasNaoLidas],
    queryFn: () =>
      chamarApi<ResultadoPesquisa<NotificacaoProjecao>>(
        `/backend/comunicacao/notificacao/pesquisa?apenasNaoLidas=${apenasNaoLidas}&tamanhoPagina=50`,
      ),
  });
}

export function enviarNotificacaoManual(dados: { papeis: Papel[]; titulo: string; texto: string }) {
  return chamarApi('/backend/comunicacao/notificacao/enviar-manual', { method: 'POST', corpo: dados });
}

export function marcarNotificacaoComoLida(identificador: string) {
  return chamarApi(`/backend/comunicacao/notificacao/${identificador}/marcar-como-lida`, { method: 'POST' });
}
