import { useId } from 'react';
import { useForm } from 'react-hook-form';
import { useAcao } from '../../comunicacao/api';
import type { Avaliacao } from './api';

interface CamposAvaliacao {
  nota: string;
  comentario: string;
}

export function FormularioAvaliacao({
  sessao,
  avaliacao,
  aoConcluir,
}: {
  sessao: string;
  avaliacao?: Avaliacao;
  aoConcluir?: () => void;
}) {
  const campo = useId();
  const formulario = useForm<CamposAvaliacao>({
    defaultValues: {
      nota: String(avaliacao?.nota ?? 5),
      comentario: avaliacao?.comentario ?? '',
    },
  });
  const acao = useAcao(aoConcluir);

  return (
    <form
      className="form-grid"
      onSubmit={formulario.handleSubmit(({ nota, comentario }) => {
        const corpo = { nota: Number(nota), comentario: comentario.trim() || null };
        acao.mutate(
          avaliacao
            ? {
                caminho: `monitoria/avaliacao/${encodeURIComponent(avaliacao.identificador)}/editar`,
                corpo,
              }
            : { caminho: 'monitoria/avaliacao/registrar', corpo: { ...corpo, sessao } },
        );
      })}
    >
      <div className="field">
        <label htmlFor={`${campo}-nota`}>Nota</label>
        <select id={`${campo}-nota`} {...formulario.register('nota')}>
          {[5, 4, 3, 2, 1].map((nota) => (
            <option key={nota} value={nota}>
              {nota} {nota === 1 ? 'estrela' : 'estrelas'}
            </option>
          ))}
        </select>
      </div>
      <div className="field full">
        <label htmlFor={`${campo}-comentario`}>Comentário (opcional)</label>
        <textarea
          id={`${campo}-comentario`}
          maxLength={1000}
          {...formulario.register('comentario')}
        />
      </div>
      <div className="form-actions full">
        <button className="button button-primary" disabled={acao.isPending}>
          {avaliacao ? 'Salvar avaliação' : 'Enviar avaliação'}
        </button>
      </div>
    </form>
  );
}
