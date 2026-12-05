import { useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../../d5';
import { consultaNotificacoes, marcarNotificacaoComoLida } from './api';

export async function loader() {
  await clienteConsultas.ensureQueryData(consultaNotificacoes(false));
  return null;
}

const TITULO_TIPO: Record<string, string> = {
  AGENDAMENTO: 'Sessão agendada',
  ALTERACAO: 'Sessão remarcada',
  CANCELAMENTO: 'Sessão cancelada',
  LEMBRETE_24H: 'Lembrete · 24 horas',
  LEMBRETE_1H: 'Lembrete · 1 hora',
  MANUAL: 'Aviso',
};

function formatarData(data: string): string {
  return new Date(data).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

export function Notificacoes() {
  const { publicar } = useNotificacoes();
  const [apenasNaoLidas, definirApenasNaoLidas] = useState(false);

  const { data } = useQuery(consultaNotificacoes(apenasNaoLidas));
  const notificacoes = data?.resultado.projecoes ?? [];

  const marcarComoLida = useMutation({
    mutationFn: (identificador: string) => marcarNotificacaoComoLida(identificador),
    onSuccess: () => {
      clienteConsultas.invalidateQueries({ queryKey: ['comunicacao', 'notificacoes'] });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <>
      <div className="page-header">
        <div>
          <div className="eyebrow">Geral</div>
          <h1>Notificações</h1>
          <p>Avisos automáticos sobre suas sessões e mensagens enviadas pela coordenação.</p>
        </div>
      </div>

      <section className="panel">
        <div className="toolbar">
          <label className="field" style={{ flexDirection: 'row', alignItems: 'center', gap: '8px' }}>
            <input
              type="checkbox"
              style={{ width: 'auto', minHeight: 0 }}
              checked={apenasNaoLidas}
              onChange={(evento) => definirApenasNaoLidas(evento.target.checked)}
            />
            <span style={{ fontWeight: 600, fontSize: '12px', color: '#4b6076' }}>Mostrar só não lidas</span>
          </label>
        </div>

        {notificacoes.length === 0 ? (
          <div className="empty">
            <span className="empty-icon" aria-hidden="true">
              ◇
            </span>
            <strong>Nenhuma notificação</strong>
          </div>
        ) : (
          <div className="list-table-wrap">
            <table className="list-table">
              <thead>
                <tr>
                  <th>Notificação</th>
                  <th>Tipo</th>
                  <th>Recebida</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {notificacoes.map((notificacao) => (
                  <tr key={notificacao.identificador}>
                    <td>
                      <strong>{notificacao.titulo}</strong>
                      <div className="subtext">{notificacao.texto}</div>
                    </td>
                    <td>{TITULO_TIPO[notificacao.tipo] ?? notificacao.tipo}</td>
                    <td>{formatarData(notificacao.criadaEm)}</td>
                    <td>
                      {notificacao.lida ? (
                        <span className="status aprovada">Lida</span>
                      ) : (
                        <button
                          className="button button-ghost button-small"
                          type="button"
                          disabled={marcarComoLida.isPending}
                          onClick={() => marcarComoLida.mutate(notificacao.identificador)}
                        >
                          Marcar como lida
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}
