import { useState } from 'react';
import { useSuspenseQuery } from '@tanstack/react-query';
import { clienteConsultas } from '../../../d5';
import { data } from '../../comunicacao/api';
import { consultaPainelAvaliacoes, TAMANHO_PAGINA_AVALIACAO } from './api';
import { AvaliacoesDaSessao } from './AvaliacoesDaSessao';

export async function loader() {
  await clienteConsultas.ensureQueryData(consultaPainelAvaliacoes());
  return null;
}

export function AvaliarSessoes() {
  const [pagina, definirPagina] = useState(0);
  const { data: painel } = useSuspenseQuery(consultaPainelAvaliacoes(pagina));

  return (
    <>
      <div className="page-header">
        <div>
          <h1>Avaliar sessões</h1>
          <p>Avalie as sessões de que participou ou que ministrou em até sete dias.</p>
        </div>
      </div>

      <section className="panel">
        <h2>Pendentes de avaliação</h2>
        {painel.pendentes.length === 0 && <p className="empty">Nenhuma sessão pendente.</p>}
        {painel.pendentes.map((sessao) => (
          <article className="item-card" key={sessao.sessao}>
            <h3>{sessao.disciplina}</h3>
            <p>{data(sessao.realizadaEm)} às {sessao.realizadaEm.slice(11, 16)} · {sessao.perfil === 'MONITOR' ? 'Monitor' : 'Aluno'}</p>
            <AvaliacoesDaSessao sessao={sessao.sessao} titulo="Avaliar sessão" />
          </article>
        ))}
      </section>

      <section className="panel">
        <h2>Sessões avaliadas</h2>
        {painel.avaliadas.total === 0 && <p className="empty">Você ainda não avaliou nenhuma sessão.</p>}
        {painel.avaliadas.projecoes.map((avaliacao) => (
          <article className="item-card" key={avaliacao.identificador}>
            <h3>{avaliacao.disciplina ?? `Sessão ${avaliacao.sessao}`}</h3>
            <p>Sua nota: {avaliacao.nota} de 5 · Avaliada em {data(avaliacao.registradaEm)}</p>
            {avaliacao.comentario && <p>{avaliacao.comentario}</p>}
            <AvaliacoesDaSessao sessao={avaliacao.sessao} />
          </article>
        ))}
        {(pagina > 0 || painel.avaliadas.total > TAMANHO_PAGINA_AVALIACAO) && (
          <div className="row-actions" aria-label="Páginas de sessões avaliadas">
            <button className="button button-small" disabled={pagina === 0} onClick={() => definirPagina(pagina - 1)}>
              Anterior
            </button>
            <button
              className="button button-small"
              disabled={(pagina + 1) * TAMANHO_PAGINA_AVALIACAO >= painel.avaliadas.total}
              onClick={() => definirPagina(pagina + 1)}
            >
              Próxima
            </button>
          </div>
        )}
      </section>
    </>
  );
}
