import { useMutation } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { useSearchParams } from 'react-router';
import { mensagemErro, useNotificacoes } from '../../../d5';
import { validarCertificado, type CertificadoPublico } from './api';

interface DadosValidacao {
  codigo: string;
}

function data(dataIso: string): string {
  return new Date(`${dataIso}T00:00:00`).toLocaleDateString('pt-BR');
}

function cargaHoraria(minutos: number): string {
  const horas = Math.floor(minutos / 60);
  const restantes = minutos % 60;
  return [horas ? `${horas} h` : '', restantes ? `${restantes} min` : ''].filter(Boolean).join(' ') || '0 min';
}

export function ValidarCertificado() {
  const [parametros] = useSearchParams();
  const { publicar } = useNotificacoes();
  const formulario = useForm<DadosValidacao>({
    mode: 'onChange',
    defaultValues: { codigo: parametros.get('codigo') ?? '' },
  });
  const validacao = useMutation<CertificadoPublico, unknown, string>({
    mutationFn: validarCertificado,
    onError: (erro) => publicar('erro', mensagemErro(erro)),
  });

  return (
    <>
      <div className="page-header">
        <div>
          <div className="eyebrow">Consulta pública</div>
          <h1>Validar certificado</h1>
          <p>Informe o código impresso no certificado para confirmar sua autenticidade.</p>
        </div>
      </div>

      <div className="content-grid">
        <section className="panel">
          <h2>Código de verificação</h2>
          <form
            className="form-grid"
            onSubmit={formulario.handleSubmit(({ codigo }) => validacao.mutate(codigo))}
            noValidate
          >
            <div className="field full">
              <label htmlFor="codigo-certificado">Código *</label>
              <input
                id="codigo-certificado"
                autoComplete="off"
                placeholder="CEM-..."
                {...formulario.register('codigo', {
                  required: true,
                  validate: (codigo) => codigo.trim().length > 0,
                })}
              />
            </div>
            <div className="form-actions">
              <button
                className="button button-primary"
                type="submit"
                disabled={!formulario.formState.isValid || validacao.isPending}
              >
                {validacao.isPending ? 'Validando…' : 'Validar certificado'}
              </button>
            </div>
          </form>
        </section>

        <section className="panel">
          <h2>Resultado</h2>
          {validacao.data ? (
            <div className="notice green">
              <span className="status-badge aprovada">Certificado válido</span>
              <h3>{validacao.data.beneficiarioNome}</h3>
              <p><strong>{validacao.data.disciplinaNome}</strong> · {validacao.data.tipo === 'ALUNO' ? 'Aluno' : 'Monitor'}</p>
              <p>{data(validacao.data.periodo.inicio)} a {data(validacao.data.periodo.fim)}</p>
              <p>{validacao.data.quantidadeSessoes} sessão(ões) · {cargaHoraria(validacao.data.cargaHorariaMinutos)}</p>
              <p>{validacao.data.emissor}</p>
              <div className="subtext">Código {validacao.data.codigo}</div>
            </div>
          ) : (
            <div className="empty">
              <span className="empty-icon" aria-hidden="true">◇</span>
              <strong>Aguardando um código</strong>
            </div>
          )}
        </section>
      </div>
    </>
  );
}
