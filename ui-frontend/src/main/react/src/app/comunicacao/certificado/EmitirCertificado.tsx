import { useMutation, useSuspenseQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { consultaUsuarios } from '../../acesso/api';
import { consultaDisciplinas } from '../../acesso/cursos/api';
import { clienteConsultas, mensagemErro, useNotificacoes } from '../../../d5';
import { emitirCertificado, type CertificadoProjecao, type CertificadoTipo } from './api';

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
    </>
  );
}
