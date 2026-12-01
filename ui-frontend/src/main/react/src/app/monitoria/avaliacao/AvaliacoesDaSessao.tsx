import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { mensagemErro } from '../../../d5';
import { consultaAvaliacoesDaSessao, TAMANHO_PAGINA_AVALIACAO } from './api';
import { FormularioAvaliacao } from './FormularioAvaliacao';

export function AvaliacoesDaSessao({
  sessao,
  titulo = 'Ver avaliações da sessão',
}: {
  sessao: string;
  titulo?: string;
}) {
  const [aberto, definirAberto] = useState(false);
  const [editando, definirEditando] = useState(false);
  const [pagina, definirPagina] = useState(0);
  const consulta = useQuery({ ...consultaAvaliacoesDaSessao(sessao, pagina), enabled: aberto });
  const resultado = consulta.data;
  const minha = resultado?.minhaAvaliacao;

  return (
    <details
      className="faq-item"
      onToggle={(evento) => {
        definirAberto(evento.currentTarget.open);
        if (!evento.currentTarget.open) definirEditando(false);
      }}
    >
      <summary>{titulo}</summary>
      {aberto && consulta.isPending && <p role="status">Carregando avaliações…</p>}
      {aberto && consulta.isError && <p role="alert">{mensagemErro(consulta.error)}</p>}
      {aberto && resultado && !consulta.isError && (
        <>
          {resultado.avaliacoes.total > 0 ? (
            <>
              <p>
                <strong>Média da sessão: {resultado.media.toLocaleString('pt-BR', { maximumFractionDigits: 2 })} de 5</strong>
                {' · '}{resultado.avaliacoes.total}{resultado.avaliacoes.total === 1 ? ' avaliação' : ' avaliações'}
              </p>
              <ul>
                {resultado.avaliacoes.projecoes.map((avaliacao) => (
                  <li key={avaliacao.identificador}>
                    <strong>{avaliacao.autorNome}</strong>
                    {' · '}{avaliacao.perfil === 'MONITOR' ? 'Monitor' : 'Aluno'}
                    {' · Nota '}{avaliacao.nota}
                    {avaliacao.comentario && <p>{avaliacao.comentario}</p>}
                  </li>
                ))}
              </ul>
            </>
          ) : (
            <p className="empty">Esta sessão ainda não tem avaliações.</p>
          )}
          {(pagina > 0 || resultado.avaliacoes.total > TAMANHO_PAGINA_AVALIACAO) && (
            <div className="row-actions" aria-label="Páginas de avaliações da sessão">
              <button className="button button-small" disabled={pagina === 0} onClick={() => definirPagina(pagina - 1)}>
                Anterior
              </button>
              <button
                className="button button-small"
                disabled={(pagina + 1) * TAMANHO_PAGINA_AVALIACAO >= resultado.avaliacoes.total}
                onClick={() => definirPagina(pagina + 1)}
              >
                Próxima
              </button>
            </div>
          )}
          {minha && <p>Sua avaliação: <strong>{minha.nota} de 5</strong></p>}
          {!resultado.prazoAberto && (
            <p>O prazo de sete dias para enviar ou editar uma avaliação terminou.</p>
          )}
          {resultado.prazoAberto && !minha && <FormularioAvaliacao sessao={sessao} />}
          {resultado.prazoAberto && minha && !editando && (
            <button className="button button-small" onClick={() => definirEditando(true)}>
              Editar minha avaliação
            </button>
          )}
          {resultado.prazoAberto && minha && editando && (
            <>
              <FormularioAvaliacao
                sessao={sessao}
                avaliacao={minha}
                aoConcluir={() => definirEditando(false)}
              />
              <button className="button button-small" onClick={() => definirEditando(false)}>
                Cancelar edição
              </button>
            </>
          )}
        </>
      )}
    </details>
  );
}
