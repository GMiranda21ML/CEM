import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { mensagemErro, useNotificacoes } from '../../../d5';
import type { Papel } from '../../acesso/api';
import { enviarNotificacaoManual } from './api';

interface DadosFormulario {
  papeis: Papel[];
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
    <>
      <div className="page-header">
        <div>
          <div className="eyebrow">Geral</div>
          <h1>Enviar notificação</h1>
          <p>Mande um aviso manual para os perfis que você escolher.</p>
        </div>
      </div>

      <section className="panel">
        <form className="form-grid" onSubmit={handleSubmit((dados) => enviar.mutate(dados))} noValidate>
          <div className="field full">
            <label htmlFor="papeis">Quem vai receber *</label>
            <div className="chips">
              {PERFIS.map((perfil) => (
                <label
                  key={perfil.valor}
                  className="chip"
                  style={{ cursor: 'pointer' }}
                >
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
    </>
  );
}
