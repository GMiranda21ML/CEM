import { useMutation, useQuery, useSuspenseQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { Link } from 'react-router';
import { consultaUsuarios } from '../../acesso/api';
import { consultaDisciplinas } from '../../acesso/cursos/api';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../../d5';
import {
  consultaCertificadosEmitidos,
  emitirCertificado,
  type CertificadoProjecao,
  type CertificadoTipo,
} from './api';

interface DadosEmissao {
  beneficiario: string;
  tipo: CertificadoTipo;
  disciplina: string;
  inicio: string;
  fim: string;
}

export async function loader() {
  await Promise.all([
    clienteConsultas.ensureQueryData(consultaUsuarios({ papel: 'ALUNO', situacao: 'ATIVO' })),
    clienteConsultas.ensureQueryData(consultaDisciplinas()),
    clienteConsultas.ensureQueryData(consultaCertificadosEmitidos()),
  ]);
  return null;
}

export function EmitirCertificado() {
  const { publicar } = useNotificacoes();
  const usuarios = useSuspenseQuery(consultaUsuarios({ papel: 'ALUNO', situacao: 'ATIVO' })).data.resultado.projecoes;
  const disciplinas = useSuspenseQuery(consultaDisciplinas()).data.resultado.projecoes;
  const formulario = useForm<DadosEmissao>({ mode: 'onChange', defaultValues: { tipo: 'ALUNO' } });
  const inicio = formulario.watch('inicio');
  const [emitido, definirEmitido] = useState<CertificadoProjecao | null>(null);
  const [beneficiarioNome, definirBeneficiarioNome] = useState('');
  const certificados = useQuery(consultaCertificadosEmitidos(beneficiarioNome)).data?.resultado ?? {
    projecoes: [],
    total: 0,
  };
  const emissao = useMutation({
    mutationFn: emitirCertificado,
    onSuccess: (certificado) => {
      definirEmitido(certificado);
      formulario.reset({ tipo: 'ALUNO', beneficiario: '', disciplina: '', inicio: '', fim: '' });
      clienteConsultas.invalidateQueries({ queryKey: ['comunicacao', 'certificados'] });
      publicar('sucesso', 'Certificado emitido.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <>
      <div className="page-header">
        <div>
          <div className="eyebrow">Área do coordenador</div>
          <h1>Emitir certificado</h1>
          <p>A elegibilidade é calculada pelas sessões realizadas e pelas faltas registradas.</p>
        </div>
      </div>

      <div className="content-grid">
        <section className="panel">
          <h2>Dados da emissão</h2>
          <form className="form-grid" onSubmit={formulario.handleSubmit((dados) => emissao.mutate(dados))} noValidate>
            <div className="field full">
              <label htmlFor="beneficiario-certificado">Beneficiário *</label>
              <select id="beneficiario-certificado" {...formulario.register('beneficiario', { required: true })}>
                <option value="">Selecione um aluno</option>
                {usuarios.map((usuario) => (
                  <option key={usuario.identificador} value={usuario.identificador}>
                    {usuario.nome} ({usuario.email})
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="tipo-certificado">Tipo *</label>
              <select id="tipo-certificado" {...formulario.register('tipo', { required: true })}>
                <option value="ALUNO">Participação como aluno</option>
                <option value="MONITOR">Atuação como monitor</option>
              </select>
            </div>
            <div className="field">
              <label htmlFor="disciplina-certificado">Disciplina *</label>
              <select id="disciplina-certificado" {...formulario.register('disciplina', { required: true })}>
                <option value="">Selecione uma disciplina</option>
                {disciplinas.map((disciplina) => (
                  <option key={disciplina.identificador} value={disciplina.identificador}>
                    {disciplina.nome} ({disciplina.codigo})
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="inicio-certificado">Data inicial *</label>
              <input id="inicio-certificado" type="date" {...formulario.register('inicio', { required: true })} />
            </div>
            <div className="field">
              <label htmlFor="fim-certificado">Data final *</label>
              <input
                id="fim-certificado"
                type="date"
                {...formulario.register('fim', {
                  required: true,
                  validate: (fim) => !inicio || fim >= inicio || 'A data final deve ser igual ou posterior à inicial.',
                })}
              />
            </div>
            <div className="form-actions">
              <button
                className="button button-primary"
                type="submit"
                disabled={!formulario.formState.isValid || emissao.isPending}
              >
                {emissao.isPending ? 'Emitindo…' : 'Emitir certificado'}
              </button>
            </div>
          </form>
        </section>

        <section className="panel">
          <h2>Última emissão</h2>
          {emitido ? (
            <div className="notice green">
              <strong>Certificado emitido para {emitido.beneficiarioNome}</strong>
              <p>{emitido.disciplinaNome} · código {emitido.codigo}</p>
            </div>
          ) : (
            <div className="empty">
              <span className="empty-icon" aria-hidden="true">◇</span>
              <strong>Nenhum certificado emitido nesta tela</strong>
            </div>
          )}
        </section>
      </div>

      <section className="panel">
        <h2>Certificados emitidos</h2>
        <p className="panel-sub">{certificados.total} certificado(s) encontrado(s).</p>
        <div className="toolbar">
          <div className="field">
            <label htmlFor="busca-certificado-beneficiario">Buscar</label>
            <input
              id="busca-certificado-beneficiario"
              value={beneficiarioNome}
              onChange={(evento) => definirBeneficiarioNome(evento.target.value)}
              placeholder="Nome do beneficiário"
            />
          </div>
        </div>
        {certificados.projecoes.length === 0 ? (
          <div className="empty">
            <span className="empty-icon" aria-hidden="true">◇</span>
            <strong>Nenhum certificado encontrado</strong>
          </div>
        ) : (
          <div className="list-table-wrap">
            <table className="list-table">
              <thead>
                <tr>
                  <th>Beneficiário</th>
                  <th>Certificado</th>
                  <th>Período</th>
                  <th>Emitido em</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {certificados.projecoes.map((certificado) => (
                  <tr key={certificado.identificador}>
                    <td><strong>{certificado.beneficiarioNome}</strong></td>
                    <td>
                      {certificado.disciplinaNome}
                      <div className="subtext">
                        {certificado.tipo === 'ALUNO' ? 'Aluno' : 'Monitor'} · {certificado.codigo}
                      </div>
                    </td>
                    <td>
                      {new Date(`${certificado.periodo.inicio}T00:00:00`).toLocaleDateString('pt-BR')}
                      {' a '}
                      {new Date(`${certificado.periodo.fim}T00:00:00`).toLocaleDateString('pt-BR')}
                    </td>
                    <td>{new Date(certificado.emitidoEm).toLocaleDateString('pt-BR')}</td>
                    <td>
                      <Link
                        className="button button-ghost button-small"
                        to={`/comunicacao/certificado/validacao?codigo=${encodeURIComponent(certificado.codigo)}`}
                      >
                        Ver
                      </Link>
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
