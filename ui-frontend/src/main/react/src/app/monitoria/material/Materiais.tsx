import { useState } from 'react';
import { useMutation, useQuery, useSuspenseQuery } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { clienteConsultas, mensagemErro, useAutenticacao, useNotificacoes } from '../../../d5';
import { consultaSessoes } from '../api';
import { anexarMaterial, consultaMateriais, editarMaterial, excluirMaterial, type MaterialProjecao } from './api';

export async function loader() {
  await clienteConsultas.ensureQueryData(consultaSessoes());
  return null;
}

interface DadosMaterial {
  titulo: string;
  link: string;
}

function formatarData(data: string): string {
  return new Date(data).toLocaleString('pt-BR', { dateStyle: 'short', timeStyle: 'short' });
}

export function Materiais() {
  const { autorizacoesDe } = useAutenticacao();
  const { publicar } = useNotificacoes();
  const podeGerenciar = Boolean(autorizacoesDe('material')?.incluir);

  const { data: sessoes } = useSuspenseQuery(consultaSessoes());
  const [sessaoSelecionada, definirSessaoSelecionada] = useState(
    sessoes.resultado.projecoes[0]?.identificador ?? '',
  );
  const [emEdicao, definirEmEdicao] = useState<MaterialProjecao | null>(null);
  const { register, handleSubmit, reset, formState } = useForm<DadosMaterial>({ mode: 'onChange' });

  const { data: materiaisResultado } = useQuery({
    ...consultaMateriais(sessaoSelecionada),
    enabled: Boolean(sessaoSelecionada),
  });
  const materiais = materiaisResultado?.resultado.projecoes ?? [];

  function invalidar() {
    clienteConsultas.invalidateQueries({ queryKey: ['monitoria', 'materiais', sessaoSelecionada] });
  }

  const anexar = useMutation({
    mutationFn: (dados: DadosMaterial) => anexarMaterial({ sessao: sessaoSelecionada, ...dados }),
    onSuccess: () => {
      reset();
      invalidar();
      publicar('sucesso', 'Material anexado.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const editar = useMutation({
    mutationFn: (dados: DadosMaterial) => editarMaterial((emEdicao as MaterialProjecao).identificador, dados),
    onSuccess: () => {
      definirEmEdicao(null);
      reset();
      invalidar();
      publicar('sucesso', 'Material atualizado.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const excluir = useMutation({
    mutationFn: (identificador: string) => excluirMaterial(identificador),
    onSuccess: () => {
      invalidar();
      publicar('sucesso', 'Material removido.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <>
      <div className="page-header">
        <div>
          <div className="eyebrow">Geral</div>
          <h1>Materiais</h1>
          <p>
            {podeGerenciar
              ? 'Anexe, edite e remova os links de materiais de apoio de uma sessão.'
              : 'Materiais de apoio das sessões em que você participa.'}
          </p>
        </div>
      </div>

      <section className="panel">
        <div className="toolbar">
          <div className="field">
            <label htmlFor="sessao">Sessão</label>
            <select
              id="sessao"
              value={sessaoSelecionada}
              onChange={(evento) => definirSessaoSelecionada(evento.target.value)}
            >
              {sessoes.resultado.projecoes.length === 0 && <option value="">Nenhuma sessão</option>}
              {sessoes.resultado.projecoes.map((sessao) => (
                <option key={sessao.identificador} value={sessao.identificador}>
                  {sessao.disciplina} · {formatarData(sessao.inicio)}
                </option>
              ))}
            </select>
          </div>
        </div>

        {podeGerenciar && (
          <form
            className="form-grid"
            onSubmit={handleSubmit((dados) => (emEdicao ? editar.mutate(dados) : anexar.mutate(dados)))}
            noValidate
          >
            <div className="field full">
              <label htmlFor="titulo">Título *</label>
              <input id="titulo" maxLength={120} {...register('titulo', { required: true })} />
            </div>
            <div className="field full">
              <label htmlFor="link">Link *</label>
              <input id="link" placeholder="https://" {...register('link', { required: true })} />
            </div>
            <div className="form-actions">
              <button
                className="button button-primary"
                type="submit"
                disabled={!formState.isValid || anexar.isPending || editar.isPending || !sessaoSelecionada}
              >
                {emEdicao ? 'Salvar alterações' : 'Anexar material →'}
              </button>
              {emEdicao && (
                <button
                  className="button button-ghost"
                  type="button"
                  onClick={() => {
                    definirEmEdicao(null);
                    reset();
                  }}
                >
                  Cancelar
                </button>
              )}
            </div>
          </form>
        )}
      </section>

      <section className="panel">
        <h2>Materiais da sessão</h2>
        {materiais.length === 0 ? (
          <div className="empty">
            <span className="empty-icon" aria-hidden="true">
              ◇
            </span>
            <strong>Nenhum material</strong>
          </div>
        ) : (
          <div className="list-table-wrap">
            <table className="list-table">
              <thead>
                <tr>
                  <th>Material</th>
                  <th>Anexado por</th>
                  <th>Data</th>
                  {podeGerenciar && <th></th>}
                </tr>
              </thead>
              <tbody>
                {materiais.map((material) => (
                  <tr key={material.identificador}>
                    <td>
                      <strong>{material.titulo}</strong>
                      <div className="subtext">
                        <a className="text-action" href={material.link} target="_blank" rel="noopener noreferrer">
                          Abrir link
                        </a>
                      </div>
                    </td>
                    <td>{material.autorNome}</td>
                    <td>{formatarData(material.criadoEm)}</td>
                    {podeGerenciar && (
                      <td>
                        <div className="row-actions">
                          <button
                            type="button"
                            className="icon-btn"
                            title="Editar"
                            aria-label="Editar"
                            onClick={() => {
                              definirEmEdicao(material);
                              reset({ titulo: material.titulo, link: material.link });
                            }}
                          >
                            ✎
                          </button>
                          <button
                            className="button button-danger button-small"
                            type="button"
                            disabled={excluir.isPending}
                            onClick={() => excluir.mutate(material.identificador)}
                          >
                            Excluir
                          </button>
                        </div>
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
