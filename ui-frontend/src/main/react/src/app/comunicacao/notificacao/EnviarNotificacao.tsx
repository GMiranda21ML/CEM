import { useState } from 'react';
import { useMutation, useQuery } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { mensagemErro, useAutenticacao, useNotificacoes } from '../../../d5';
import type { Papel } from '../../acesso/api';
import { consultaGruposDeDisciplina, enviarNotificacaoManual, enviarNotificacaoManualPorDisciplina } from './api';

interface DadosFormulario {
  papeis: Papel[];
  titulo: string;
  texto: string;
}

interface DadosFormularioDisciplina {
  disciplina: string;
  titulo: string;
  texto: string;
}

const PERFIS: { valor: Papel; rotulo: string }[] = [
  { valor: 'ADMINISTRADOR', rotulo: 'Administrador' },
  { valor: 'COORDENADOR', rotulo: 'Coordenador' },
  { valor: 'PROFESSOR', rotulo: 'Professor' },
  { valor: 'ALUNO', rotulo: 'Aluno' },
];

export function EnviarNotificacao() {
  const { autorizacoesDe } = useAutenticacao();
  const podeEnviarPorDisciplina = Boolean(
    (autorizacoesDe('notificacao') as { enviarManualPorDisciplina?: boolean } | undefined)?.enviarManualPorDisciplina,
  );
  const [porDisciplina, definirPorDisciplina] = useState(false);

  return (
    <>
      <div className="page-header">
        <div>
          <div className="eyebrow">Geral</div>
          <h1>Enviar notificação</h1>
          <p>Mande um aviso manual para quem você escolher.</p>
        </div>
      </div>

      {podeEnviarPorDisciplina && (
        <section className="panel">
          <div className="toolbar">
            <label className="field" style={{ flexDirection: 'row', alignItems: 'center', gap: '8px' }}>
              <input
                type="radio"
                name="modo-envio"
                style={{ width: 'auto', minHeight: 0 }}
                checked={!porDisciplina}
                onChange={() => definirPorDisciplina(false)}
              />
              <span style={{ fontWeight: 600, fontSize: '12px', color: '#4b6076' }}>Por perfil</span>
            </label>
            <label className="field" style={{ flexDirection: 'row', alignItems: 'center', gap: '8px' }}>
              <input
                type="radio"
                name="modo-envio"
                style={{ width: 'auto', minHeight: 0 }}
                checked={porDisciplina}
                onChange={() => definirPorDisciplina(true)}
              />
              <span style={{ fontWeight: 600, fontSize: '12px', color: '#4b6076' }}>Por disciplina</span>
            </label>
          </div>
        </section>
      )}

      {porDisciplina ? <EnviarPorDisciplina /> : <EnviarPorPerfil />}
    </>
  );
}

function EnviarPorPerfil() {
  const { publicar } = useNotificacoes();
  const { register, handleSubmit, reset, formState } = useForm<DadosFormulario>({
    mode: 'onChange',
    defaultValues: { papeis: [] },
  });

  const enviar = useMutation({
    mutationFn: (dados: DadosFormulario) => enviarNotificacaoManual(dados),
    onSuccess: () => {
      reset({ papeis: [], titulo: '', texto: '' });
      publicar('sucesso', 'Notificação enviada.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <section className="panel">
      <form className="form-grid" onSubmit={handleSubmit((dados) => enviar.mutate(dados))} noValidate>
        <div className="field full">
          <label htmlFor="papeis">Quem vai receber *</label>
          <div className="chips">
            {PERFIS.map((perfil) => (
              <label key={perfil.valor} className="chip" style={{ cursor: 'pointer' }}>
                <input
                  type="checkbox"
                  style={{ width: 'auto', minHeight: 0 }}
                  value={perfil.valor}
                  {...register('papeis', { required: true })}
                />
                {perfil.rotulo}
              </label>
            ))}
          </div>
        </div>
        <div className="field full">
          <label htmlFor="titulo">Título *</label>
          <input id="titulo" maxLength={80} {...register('titulo', { required: true })} />
        </div>
        <div className="field full">
          <label htmlFor="texto">Mensagem *</label>
          <textarea
            id="texto"
            rows={4}
            maxLength={500}
            style={{
              width: '100%',
              background: '#fff',
              color: 'var(--ink)',
              border: '1px solid #d9e3eb',
              borderRadius: '10px',
              padding: '10px 12px',
            }}
            {...register('texto', { required: true })}
          />
        </div>
        <div className="form-actions">
          <button className="button button-primary" type="submit" disabled={!formState.isValid || enviar.isPending}>
            Enviar notificação →
          </button>
        </div>
      </form>
    </section>
  );
}

function EnviarPorDisciplina() {
  const { publicar } = useNotificacoes();
  const { data: grupos } = useQuery(consultaGruposDeDisciplina);
  const { register, handleSubmit, reset, formState } = useForm<DadosFormularioDisciplina>({
    mode: 'onChange',
  });

  const enviar = useMutation({
    mutationFn: (dados: DadosFormularioDisciplina) => enviarNotificacaoManualPorDisciplina(dados),
    onSuccess: () => {
      reset({ disciplina: '', titulo: '', texto: '' });
      publicar('sucesso', 'Notificação enviada.');
    },
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  const semGrupos = (grupos ?? []).length === 0;

  return (
    <section className="panel">
      {semGrupos ? (
        <div className="empty">
          <span className="empty-icon" aria-hidden="true">
            ◇
          </span>
          <strong>Nenhuma disciplina com sessões para notificar</strong>
        </div>
      ) : (
        <form className="form-grid" onSubmit={handleSubmit((dados) => enviar.mutate(dados))} noValidate>
          <div className="field full">
            <label htmlFor="disciplina">Disciplina *</label>
            <select id="disciplina" {...register('disciplina', { required: true })}>
              <option value="">Selecione</option>
              {(grupos ?? []).map((grupo) => (
                <option key={grupo.disciplina} value={grupo.disciplina}>
                  Alunos das sessões de {grupo.disciplina} ({grupo.quantidadeAlunos})
                </option>
              ))}
            </select>
          </div>
          <div className="field full">
            <label htmlFor="titulo-disciplina">Título *</label>
            <input id="titulo-disciplina" maxLength={80} {...register('titulo', { required: true })} />
          </div>
          <div className="field full">
            <label htmlFor="texto-disciplina">Mensagem *</label>
            <textarea
              id="texto-disciplina"
              rows={4}
              maxLength={500}
              style={{
                width: '100%',
                background: '#fff',
                color: 'var(--ink)',
                border: '1px solid #d9e3eb',
                borderRadius: '10px',
                padding: '10px 12px',
              }}
              {...register('texto', { required: true })}
            />
          </div>
          <div className="form-actions">
            <button className="button button-primary" type="submit" disabled={!formState.isValid || enviar.isPending}>
              Enviar notificação →
            </button>
          </div>
        </form>
      )}
    </section>
  );
}
