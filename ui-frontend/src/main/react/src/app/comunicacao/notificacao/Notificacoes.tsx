import { useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../../d5';
import {
  alterarPreferenciaNotificacaoPorEmail,
  consultaNotificacoes,
  consultaPreferenciaNotificacao,
  marcarNotificacaoComoLida,
  marcarTodasNotificacoesComoLidas,
} from './api';

export async function loader() {
  await clienteConsultas.ensureQueryData(consultaNotificacoes(false));
  await clienteConsultas.ensureQueryData(consultaPreferenciaNotificacao);
  return null;
}

const TITULO_TIPO: Record<string, string> = {
  AGENDAMENTO: 'Sessão agendada',
  ALTERACAO: 'Sessão remarcada',
  CANCELAMENTO: 'Sessão cancelada',
  RESPOSTA_SESSAO: 'Resposta sobre sessão',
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
  const [enviadasPorMim, definirEnviadasPorMim] = useState(false);

  const { data } = useQuery(consultaNotificacoes(apenasNaoLidas, enviadasPorMim));
  const notificacoes = data?.resultado.projecoes ?? [];

  const { data: preferencia } = useQuery(consultaPreferenciaNotificacao);

  const marcarComoLida = useMutation({
    mutationFn: (identificador: string) => marcarNotificacaoComoLida(identificador),
    onSuccess: () => {
      clienteConsultas.invalidateQueries({ queryKey: ['comunicacao', 'notificacoes'] });
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const marcarTodasComoLidas = useMutation({
    mutationFn: () => marcarTodasNotificacoesComoLidas(),
    onSuccess: () => {
      clienteConsultas.invalidateQueries({ queryKey: ['comunicacao', 'notificacoes'] });
      publicar('sucesso', 'Todas as notificações foram marcadas como lidas.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const alterarPreferencia = useMutation({
    mutationFn: (receberPorEmail: boolean) => alterarPreferenciaNotificacaoPorEmail(receberPorEmail),
    onSuccess: () => {
      clienteConsultas.invalidateQueries({ queryKey: ['acesso', 'usuario', 'minha-preferencia-notificacao'] });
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
        <div className="toolbar" style={{ justifyContent: 'space-between', flexWrap: 'wrap', gap: '12px' }}>
          <div style={{ display: 'flex', gap: '16px', flexWrap: 'wrap', alignItems: 'center' }}>
            <label className="field" style={{ flexDirection: 'row', alignItems: 'center', gap: '8px' }}>
              <input
                type="radio"
                name="aba-notificacoes"
                style={{ width: 'auto', minHeight: 0 }}
                checked={!enviadasPorMim}
                onChange={() => definirEnviadasPorMim(false)}
              />
              <span style={{ fontWeight: 600, fontSize: '12px', color: '#4b6076' }}>Recebidas</span>
            </label>
            <label className="field" style={{ flexDirection: 'row', alignItems: 'center', gap: '8px' }}>
              <input
                type="radio"
                name="aba-notificacoes"
                style={{ width: 'auto', minHeight: 0 }}
                checked={enviadasPorMim}
                onChange={() => definirEnviadasPorMim(true)}
              />
              <span style={{ fontWeight: 600, fontSize: '12px', color: '#4b6076' }}>Enviadas por mim</span>
            </label>
            {!enviadasPorMim && (
              <label className="field" style={{ flexDirection: 'row', alignItems: 'center', gap: '8px' }}>
                <input
                  type="checkbox"
                  style={{ width: 'auto', minHeight: 0 }}
                  checked={apenasNaoLidas}
                  onChange={(evento) => definirApenasNaoLidas(evento.target.checked)}
                />
                <span style={{ fontWeight: 600, fontSize: '12px', color: '#4b6076' }}>Mostrar só não lidas</span>
              </label>
            )}
            <label className="field" style={{ flexDirection: 'row', alignItems: 'center', gap: '8px' }}>
              <input
                type="checkbox"
                style={{ width: 'auto', minHeight: 0 }}
                checked={preferencia?.receberPorEmail ?? false}
                disabled={alterarPreferencia.isPending}
                onChange={(evento) => alterarPreferencia.mutate(evento.target.checked)}
              />
              <span style={{ fontWeight: 600, fontSize: '12px', color: '#4b6076' }}>
                Também receber por e-mail
              </span>
            </label>
          </div>
          {!enviadasPorMim && (
            <button
              className="button button-ghost button-small"
              type="button"
              disabled={marcarTodasComoLidas.isPending}
              onClick={() => marcarTodasComoLidas.mutate()}
            >
              Marcar todas como lidas
            </button>
          )}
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
                  <th>{enviadasPorMim ? 'Enviada' : 'Recebida'}</th>
                  {!enviadasPorMim && <th></th>}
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
                    {!enviadasPorMim && (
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
                    )}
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
