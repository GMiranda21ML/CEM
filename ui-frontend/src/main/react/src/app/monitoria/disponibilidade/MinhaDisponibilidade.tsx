import { useState } from 'react';
import { useSuspenseQuery } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { clienteConsultas, useAutenticacao } from '../../../d5';
import { useAcao } from '../../comunicacao/api';
import {
  consultaContexto,
  consultaDisponibilidades,
  consultaDisciplinasAgenda,
  type Disponibilidade,
} from '../api';

const diasDaSemana = ['Segunda', 'Terça', 'Quarta', 'Quinta', 'Sexta', 'Sábado', 'Domingo'];

type DadosDisponibilidade = {
  disciplina: string;
  monitor: string;
  campus: string;
  diaSemana: string;
  inicio: string;
  fim: string;
};

export async function loader() {
  await Promise.all([
    clienteConsultas.ensureQueryData(consultaContexto),
    clienteConsultas.ensureQueryData(consultaDisponibilidades()),
    clienteConsultas.ensureQueryData(consultaDisciplinasAgenda),
  ]);
  return null;
}

export function MinhaDisponibilidade() {
  const { autorizacoes, autorizacoesDe } = useAutenticacao();
  const coordenador = autorizacoes.includes('COORDENADOR');
  const permissaoDisponibilidade = autorizacoesDe('disponibilidade');
  const { data: contexto } = useSuspenseQuery(consultaContexto);
  const { data: disciplinas } = useSuspenseQuery(consultaDisciplinasAgenda);
  const { data: consultaHorarios } = useSuspenseQuery(consultaDisponibilidades());
  const [edicao, definirEdicao] = useState<Disponibilidade | null>(null);
  const form = useForm<DadosDisponibilidade>({
    defaultValues: {
      monitor: coordenador ? '' : contexto.usuario,
      diaSemana: '1',
    },
  });
  const horarios = consultaHorarios.resultado.projecoes;
  const monitores = contexto.pessoas.filter((pessoa) => pessoa.papel === 'ALUNO');
  const nome = (id: string) => contexto.pessoas.find((pessoa) => pessoa.identificador === id)?.nome ?? id;
  const horariosVisiveis = coordenador ? horarios : horarios.filter((horario) => horario.monitor === contexto.usuario);
  const horasSemana = horariosVisiveis.reduce((total, horario) => {
    const [inicioHora, inicioMinuto] = horario.inicio.split(':').map(Number);
    const [fimHora, fimMinuto] = horario.fim.split(':').map(Number);
    return total + (fimHora * 60 + fimMinuto - inicioHora * 60 - inicioMinuto) / 60;
  }, 0);
  const horariosPorDia = new Map<number, Disponibilidade[]>();
  for (const horario of horariosVisiveis) {
    horariosPorDia.set(horario.diaSemana, [...(horariosPorDia.get(horario.diaSemana) ?? []), horario]);
  }
  const acao = useAcao(() => {
    definirEdicao(null);
    form.reset({ monitor: coordenador ? '' : contexto.usuario, diaSemana: '1' });
  });

  function editar(horario: Disponibilidade) {
    definirEdicao(horario);
    form.reset({
      disciplina: disciplinas.find((disciplina) => disciplina.nome === horario.disciplina)?.codigo ?? horario.disciplina,
      monitor: horario.monitor,
      campus: horario.campus,
      diaSemana: String(horario.diaSemana),
      inicio: horario.inicio,
      fim: horario.fim,
    });
  }

  return (
    <>
      <div className="page-header">
        <div>
          <span className="eyebrow">MONITORIA</span>
          <h1>{coordenador ? 'Disponibilidade dos monitores' : 'Minha disponibilidade'}</h1>
          <p>Organize seus horários semanais por dia, disciplina e campus.</p>
        </div>
      </div>

      {(coordenador || permissaoDisponibilidade?.incluir) && (
        <section className="panel">
          <h2>{edicao ? 'Editar horário' : 'Cadastrar horário'}</h2>
          <p className="panel-sub">{horasSemana} h cadastradas · limite de 20 h por semana · entre 7h e 22h, sem sobreposição.</p>
          {!coordenador && (
            <progress aria-label="Horas semanais de disponibilidade" max={20} value={Math.min(horasSemana, 20)} />
          )}
          <form
            className="form-grid"
            onSubmit={form.handleSubmit((dados) =>
              acao.mutate({
                caminho: edicao
                  ? `monitoria/disponibilidade/${edicao.identificador}/alterar`
                  : 'monitoria/disponibilidade/incluir',
                corpo: {
                  ...dados,
                  monitor: coordenador ? dados.monitor : contexto.usuario,
                  diaSemana: Number(dados.diaSemana),
                  identificador: edicao?.identificador ?? null,
                },
              }),
            )}
          >
            <div className="field">
              <label htmlFor="disp-disciplina">Disciplina *</label>
              <select id="disp-disciplina" required {...form.register('disciplina', { required: true })}>
                <option value="">Selecione uma disciplina</option>
                {disciplinas.map((disciplina) => (
                  <option key={disciplina.identificador} value={disciplina.codigo}>
                    {disciplina.codigo} — {disciplina.nome}
                  </option>
                ))}
              </select>
            </div>
            {coordenador && (
              <div className="field">
                <label htmlFor="disp-monitor">Monitor *</label>
                <select id="disp-monitor" required {...form.register('monitor', { required: true })}>
                  <option value="">Selecione</option>
                  {monitores.map((pessoa) => (
                    <option key={pessoa.identificador} value={pessoa.identificador}>{pessoa.nome}</option>
                  ))}
                </select>
              </div>
            )}
            <div className="field">
              <label htmlFor="disp-campus">Campus *</label>
              <select id="disp-campus" required {...form.register('campus', { required: true })}>
                <option value="">Selecione</option>
                {contexto.campus.map((campus) => (
                  <option key={campus.identificador} value={campus.identificador}>{campus.nome}</option>
                ))}
              </select>
            </div>
            <div className="field">
              <label htmlFor="disp-dia">Dia da semana *</label>
              <select id="disp-dia" {...form.register('diaSemana')}>
                {diasDaSemana.map((dia, indice) => <option value={indice + 1} key={dia}>{dia}</option>)}
              </select>
            </div>
            <div className="field">
              <label htmlFor="disp-inicio">Início *</label>
              <input id="disp-inicio" type="time" min="07:00" max="21:59" required {...form.register('inicio', { required: true, min: '07:00', max: '21:59' })} />
            </div>
            <div className="field">
              <label htmlFor="disp-fim">Fim *</label>
              <input id="disp-fim" type="time" min="07:01" max="22:00" required {...form.register('fim', {
                required: true,
                min: '07:01',
                max: '22:00',
                validate: (fim) => !form.getValues('inicio') || fim > form.getValues('inicio'),
              })} />
            </div>
            <div className="form-actions full">
              <button className="button button-primary" disabled={acao.isPending}>
                {edicao ? 'Salvar alterações' : 'Salvar disponibilidade'}
              </button>
              {edicao && <button className="button" type="button" onClick={() => {
                definirEdicao(null);
                form.reset({ monitor: coordenador ? '' : contexto.usuario, diaSemana: '1' });
              }}>Cancelar edição</button>}
            </div>
          </form>
        </section>
      )}

      <section className="panel">
        <h2>Minha semana</h2>
        {coordenador && <p className="panel-sub">A coordenação pode consultar e editar os horários cadastrados pelos monitores.</p>}
        <div className="availability-week">
          {diasDaSemana.map((dia, indice) => {
            const itens = [...(horariosPorDia.get(indice + 1) ?? [])]
              .sort((a, b) => a.inicio.localeCompare(b.inicio));
            return (
              <section className="availability-day" key={dia} aria-label={dia}>
                <h3>{dia}</h3>
                {itens.length === 0 && <p className="empty">Sem horários</p>}
                {itens.map((horario) => (
                  <article className="item-card" key={horario.identificador}>
                    <strong>{horario.inicio.slice(0, 5)}–{horario.fim.slice(0, 5)}</strong>
                    <p>{horario.disciplina}</p>
                    <p>{contexto.campus.find((campus) => campus.identificador === horario.campus)?.nome ?? 'Campus'}</p>
                    {coordenador && <p>Monitor: {nome(horario.monitor)}</p>}
                    {(coordenador || horario.monitor === contexto.usuario) && (
                      <div className="row-actions">
                        <button className="button button-small" type="button" onClick={() => editar(horario)}>Editar</button>
                        <button className="button button-danger button-small" type="button" disabled={acao.isPending}
                          onClick={() => acao.mutate({ caminho: `monitoria/disponibilidade/${horario.identificador}/excluir` })}>
                          Excluir
                        </button>
                      </div>
                    )}
                  </article>
                ))}
              </section>
            );
          })}
        </div>
        {!horariosVisiveis.length && <p className="empty">Nenhuma disponibilidade cadastrada</p>}
      </section>
    </>
  );
}
