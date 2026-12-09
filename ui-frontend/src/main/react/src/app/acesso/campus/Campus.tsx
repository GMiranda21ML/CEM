import { useMutation, useSuspenseQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../../d5';
import {
  alterarCampus,
  cadastrarCampus,
  consultaCampi,
  inativarCampus,
  reativarCampus,
  type CampusProjecao,
  type CampusSituacao,
} from './api';

interface DadosCampus {
  nome: string;
  endereco: string;
}

export async function loader() {
  await clienteConsultas.ensureQueryData(consultaCampi());
  return null;
}

export function Campus() {
  const { publicar } = useNotificacoes();
  const [nome, definirNome] = useState('');
  const [situacao, definirSituacao] = useState<CampusSituacao | ''>('');
  const [campusEmEdicao, definirCampusEmEdicao] = useState<CampusProjecao | null>(null);
  const { data } = useSuspenseQuery(consultaCampi({
    nome: nome || undefined,
    situacao: situacao || undefined,
  }));
  const formulario = useForm<DadosCampus>({ mode: 'onChange' });

  const atualizar = () => clienteConsultas.invalidateQueries({ queryKey: ['acesso', 'campus'] });
  const salvar = useMutation({
    mutationFn: (dados: DadosCampus) => {
      const normalizados = { nome: dados.nome.trim(), endereco: dados.endereco.trim() || null };
      return campusEmEdicao
        ? alterarCampus(campusEmEdicao, normalizados)
        : cadastrarCampus(normalizados);
    },
    onSuccess: () => {
      formulario.reset();
      definirCampusEmEdicao(null);
      atualizar();
      publicar('sucesso', campusEmEdicao ? 'Campus alterado.' : 'Campus cadastrado.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const inativar = useMutation({
    mutationFn: inativarCampus,
    onSuccess: () => {
      atualizar();
      publicar('sucesso', 'Campus inativado.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });
  const reativar = useMutation({
    mutationFn: reativarCampus,
    onSuccess: () => {
      atualizar();
      publicar('sucesso', 'Campus reativado.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <>
      <div className="page-header">
        <div>
          <div className="eyebrow">Área do coordenador</div>
          <h1>Gerenciamento de campus</h1>
          <p>Cadastre os locais onde serão oferecidas monitorias e mentorias.</p>
        </div>
      </div>

      <div className="content-grid">
        <section className="panel">
          <h2>{campusEmEdicao ? 'Editar campus' : 'Cadastrar campus'}</h2>
          <form
            className="form-grid"
            onSubmit={formulario.handleSubmit((dados) => salvar.mutate(dados))}
            noValidate
          >
            <div className="field full">
              <label htmlFor="nome-campus">Nome *</label>
              <input
                id="nome-campus"
                maxLength={150}
                {...formulario.register('nome', {
                  required: true,
                  maxLength: 150,
                  validate: (valor) => valor.trim().length > 0,
                })}
              />
            </div>
            <div className="field full">
              <label htmlFor="endereco-campus">Endereço</label>
              <input id="endereco-campus" maxLength={250} {...formulario.register('endereco', { maxLength: 250 })} />
            </div>
            <div className="form-actions">
              <button
                className="button button-primary"
                type="submit"
                disabled={!formulario.formState.isValid || salvar.isPending}
              >
                {campusEmEdicao ? 'Salvar alterações' : 'Cadastrar'}
              </button>
              {campusEmEdicao && (
                <button
                  className="button button-ghost"
                  type="button"
                  onClick={() => {
                    definirCampusEmEdicao(null);
                    formulario.reset();
                  }}
                >
                  Cancelar
                </button>
              )}
            </div>
          </form>
        </section>

        <section className="panel">
          <h2>Campus cadastrados</h2>
          <p className="panel-sub">{data.resultado.total} campus encontrado(s).</p>
          <div className="toolbar">
            <div className="field">
              <label htmlFor="busca-campus">Buscar</label>
              <input
                id="busca-campus"
                value={nome}
                onChange={(evento) => definirNome(evento.target.value)}
                placeholder="Nome do campus"
              />
            </div>
            <div className="field">
              <label htmlFor="situacao-campus">Situação</label>
              <select
                id="situacao-campus"
                value={situacao}
                onChange={(evento) => definirSituacao(evento.target.value as CampusSituacao | '')}
              >
                <option value="">Todos</option>
                <option value="ATIVO">Ativos</option>
                <option value="INATIVO">Inativos</option>
              </select>
            </div>
          </div>

          {data.resultado.projecoes.length === 0 ? (
            <div className="empty">
              <span className="empty-icon" aria-hidden="true">◇</span>
              <strong>Nenhum campus encontrado</strong>
            </div>
          ) : (
            <div className="list-table-wrap">
              <table className="list-table">
                <thead>
                  <tr>
                    <th>Campus</th>
                    <th>Situação</th>
                    <th></th>
                  </tr>
                </thead>
                <tbody>
                  {data.resultado.projecoes.map((campus) => (
                    <tr key={campus.identificador}>
                      <td>
                        <strong>{campus.nome}</strong>
                        <div className="subtext">{campus.endereco || 'Endereço não informado'}</div>
                        <div className="subtext">
                          {campus.quantidadeHorariosDisponibilidade} horário(s) de disponibilidade
                        </div>
                      </td>
                      <td>
                        <span className={`status ${campus.situacao === 'ATIVO' ? 'aprovada' : 'encerrada'}`}>
                          {campus.situacao === 'ATIVO' ? 'Ativo' : 'Inativo'}
                        </span>
                      </td>
                      <td>
                        <div className="row-actions">
                          <button
                            className="button button-ghost button-small"
                            type="button"
                            aria-label={`Editar ${campus.nome}`}
                            onClick={() => {
                              definirCampusEmEdicao(campus);
                              formulario.reset({ nome: campus.nome, endereco: campus.endereco ?? '' });
                            }}
                          >
                            Editar
                          </button>
                          {campus.situacao === 'ATIVO' ? (
                            <button
                              className="button button-ghost button-small"
                              type="button"
                              disabled={inativar.isPending}
                              onClick={() => inativar.mutate(campus.identificador)}
                            >
                              Inativar
                            </button>
                          ) : (
                            <button
                              className="button button-ghost button-small"
                              type="button"
                              disabled={reativar.isPending}
                              onClick={() => reativar.mutate(campus.identificador)}
                            >
                              Reativar
                            </button>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </section>
      </div>
    </>
  );
}
