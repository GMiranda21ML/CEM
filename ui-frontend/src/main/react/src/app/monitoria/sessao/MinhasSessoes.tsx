import { CartaoSessao } from './CartaoSessao';
import { useState } from 'react';
import { useSuspenseQuery } from '@tanstack/react-query';
import { useForm } from 'react-hook-form';
import { clienteConsultas, useAutenticacao } from '../../../d5';
import { useAcao } from '../../comunicacao/api';
import {
  consultaContexto,
  consultaDisciplinasAgenda,
  consultaFaltas,
  consultaSessoes,
} from '../api';

export async function loader() {
  await Promise.all([
    clienteConsultas.ensureQueryData(consultaContexto),
    clienteConsultas.ensureQueryData(consultaSessoes()),
    clienteConsultas.ensureQueryData(consultaDisciplinasAgenda),
    clienteConsultas.ensureQueryData(consultaFaltas()),
  ]);
  return null;
}
export function MinhasSessoes() {
  const { autorizacoesDe, autorizacoes } = useAutenticacao();
  const coordenador = autorizacoes.includes('COORDENADOR');
  const autorizacoesSessao = autorizacoesDe('sessao') as AutorizacoesSessao | undefined;
  const { data: contexto } = useSuspenseQuery(consultaContexto);
  const { data: disciplinas } = useSuspenseQuery(consultaDisciplinasAgenda);
  const { data: sessoes } = useSuspenseQuery(consultaSessoes());
  const { data: faltas } = useSuspenseQuery(consultaFaltas());
  const [filtro, definirFiltro] = useState({ texto: '', de: '', ate: '', situacao: 'TODAS' });
  const formSessao = useForm<{
    disciplina: string;
    professor: string;
    monitor: string;
    campus: string;
    sala: string;
    alunos: string[];
    inicio: string;
    fim: string;
  }>({ defaultValues: { alunos: [], monitor: contexto.usuario } });
  const monitorSelecionado = formSessao.watch('monitor');
  const disciplinaSelecionada = formSessao.watch('disciplina');
  const acao = useAcao(() => {
    formSessao.reset({ alunos: [], monitor: contexto.usuario });
  });
  const nome = (id: string) => contexto.pessoas.find((p) => p.identificador === id)?.nome ?? id;
  const alunos = contexto.pessoas.filter((p) => p.papel === 'ALUNO');
  const disciplinaDaSessao = disciplinas.find((disciplina) => disciplina.codigo === disciplinaSelecionada);
  const normalizarCurso = (valor: string | null | undefined) => (valor ?? '').trim().toLocaleLowerCase('pt-BR');
  const alunosElegiveis = alunos.filter((p) => p.identificador !== monitorSelecionado
    && Boolean(disciplinaDaSessao)
    && [disciplinaDaSessao?.cursoNome, disciplinaDaSessao?.cursoSigla]
      .some((curso) => curso && normalizarCurso(p.curso) === normalizarCurso(curso)));
  const professores = contexto.pessoas.filter((p) => p.papel === 'PROFESSOR');
  const sessoesFiltradas = sessoes.resultado.projecoes.filter((sessao) => {
    const inicio = new Date(sessao.inicio);
    const textoOk = !filtro.texto || sessao.disciplina.toLocaleLowerCase().includes(filtro.texto.toLocaleLowerCase());
    const dataOk = (!filtro.de || inicio >= new Date(`${filtro.de}T00:00:00`)) && (!filtro.ate || inicio <= new Date(`${filtro.ate}T23:59:59`));
    const situacaoOk = filtro.situacao === 'TODAS' || (filtro.situacao === 'CANCELADAS' ? sessao.cancelada : filtro.situacao === 'HISTORICO' ? !sessao.cancelada && new Date(sessao.fim) <= new Date() : !sessao.cancelada && new Date(sessao.fim) > new Date());
    return textoOk && dataOk && situacaoOk;
  });
  const sessoesFuturas = sessoesFiltradas.filter((sessao) => !sessao.cancelada && new Date(sessao.fim) > new Date());
  const sessoesHistorico = sessoesFiltradas.filter((sessao) => sessao.cancelada || new Date(sessao.fim) <= new Date());
  return (
    <>
      <div className="page-header">
        <div>
          <span className="eyebrow">MONITORIA</span>
          <h1>{coordenador ? 'Acompanhamento de sessões' : 'Minhas sessões'}</h1>
        </div>
      </div>
      <div className="content-grid">
        {(coordenador || autorizacoesSessao?.registrar) && (
          <section className="panel">
            <h2>Cadastrar sessão</h2>
            <form
              className="form-grid"
              onSubmit={formSessao.handleSubmit((v) =>
                acao.mutate({
                  caminho: 'monitoria/sessao/registrar',
                  corpo: {
                    ...v,
                    monitor: coordenador ? v.monitor : contexto.usuario,
                    identificador: null,
                    cancelada: false,
                  },
                }),
              )}
            >
              <div className="field full">
                <label htmlFor="sessao-disciplina">Disciplina *</label>
                <select
                  id="sessao-disciplina"
                  required
                  {...formSessao.register('disciplina', { required: true })}
                >
                  <option value="">Selecione uma disciplina</option>
                  {disciplinas.map((disciplina) => (
                    <option key={disciplina.identificador} value={disciplina.codigo}>
                      {disciplina.codigo} — {disciplina.nome}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label htmlFor="sessao-professor">Professor *</label>
                <select
                  id="sessao-professor"
                  required
                  {...formSessao.register('professor', { required: true })}
                >
                  <option value="">Selecione</option>
                  {professores.map((p) => (
                    <option key={p.identificador} value={p.identificador}>
                      {p.nome}
                    </option>
                  ))}
                </select>
              </div>
              {coordenador ? <div className="field">
                <label htmlFor="sessao-monitor">Monitor *</label>
                <select
                  id="sessao-monitor"
                  required
                  {...formSessao.register('monitor', { required: true })}
                >
                  <option value="">Selecione</option>
                  {alunos.map((p) => (
                    <option key={p.identificador} value={p.identificador}>
                      {p.nome}
                    </option>
                  ))}
                </select>
              </div> : <div className="field"><label>Monitor</label><input value={nome(contexto.usuario)} readOnly /></div>}
              <div className="field">
                <label htmlFor="sessao-campus">Campus *</label>
                <select
                  id="sessao-campus"
                  required
                  {...formSessao.register('campus', { required: true })}
                >
                  <option value="">Selecione</option>
                  {contexto.campus.map((c) => (
                    <option key={c.identificador} value={c.identificador}>
                      {c.nome}
                    </option>
                  ))}
                </select>
              </div>
              <div className="field">
                <label htmlFor="sessao-alunos">Alunos *</label>
                <select
                  id="sessao-alunos"
                  multiple
                  required
                  {...formSessao.register('alunos', { required: true })}
                >
                  {alunosElegiveis.map((p) => (
                    <option key={p.identificador} value={p.identificador}>
                      {p.nome}
                    </option>
                  ))}
                </select>
                <small>Selecione um ou mais alunos.</small>
              </div>
              <div className="field">
                <label htmlFor="sessao-sala">Sala *</label>
                <input id="sessao-sala" required maxLength={100} {...formSessao.register('sala', { required: true })} />
              </div>
              <div className="field">
                <label htmlFor="sessao-inicio">Início *</label>
                <input
                  id="sessao-inicio"
                  type="datetime-local"
                  required
                  {...formSessao.register('inicio', { required: true })}
                />
              </div>
              <div className="field">
                <label htmlFor="sessao-fim">Fim *</label>
                <input
                  id="sessao-fim"
                  type="datetime-local"
                  required
                  {...formSessao.register('fim', { required: true })}
                />
              </div>
              <div className="form-actions full">
                <button className="button button-primary" disabled={acao.isPending}>
                  Cadastrar sessão
                </button>
              </div>
            </form>
          </section>
        )}
      </div>
      <section className="panel">
        <h2>{coordenador ? 'Sessões' : 'Minhas sessões'}</h2>
        <div className="form-grid">
          <div className="field"><label htmlFor="filtro-sessao-disciplina">Disciplina</label><input id="filtro-sessao-disciplina" value={filtro.texto} onChange={(e) => definirFiltro({ ...filtro, texto: e.target.value })} /></div>
          <div className="field"><label htmlFor="filtro-sessao-de">A partir de</label><input id="filtro-sessao-de" type="date" value={filtro.de} onChange={(e) => definirFiltro({ ...filtro, de: e.target.value })} /></div>
          <div className="field"><label htmlFor="filtro-sessao-ate">Até</label><input id="filtro-sessao-ate" type="date" value={filtro.ate} onChange={(e) => definirFiltro({ ...filtro, ate: e.target.value })} /></div>
          <div className="field"><label htmlFor="filtro-sessao-situacao">Período</label><select id="filtro-sessao-situacao" value={filtro.situacao} onChange={(e) => definirFiltro({ ...filtro, situacao: e.target.value })}><option value="TODAS">Todas</option><option value="FUTURAS">Próximas</option><option value="HISTORICO">Histórico</option><option value="CANCELADAS">Canceladas</option></select></div>
        </div>
        {!coordenador && <h3>Próximas sessões</h3>}
        {(coordenador ? sessoesFiltradas : sessoesFuturas).map((s) => (
          <CartaoSessao
            key={s.identificador}
            sessao={s}
            cursosDaDisciplina={disciplinas
              .filter((disciplina) => disciplina.nome === s.disciplina || disciplina.codigo === s.disciplina)
              .flatMap((disciplina) => [disciplina.cursoNome, disciplina.cursoSigla ?? ''])}
            contexto={contexto}
            faltas={faltas.resultado.projecoes}
            coordenador={coordenador}
          />
        ))}
        {!coordenador && <>
          <h3>Histórico de sessões</h3>
          <div className="list-table-wrap"><table className="list-table"><thead><tr><th>Disciplina</th><th>Data</th><th>Campus</th><th>Presença</th></tr></thead><tbody>
            {sessoesHistorico.map((sessao) => {
              const falta = faltas.resultado.projecoes.some((item) => item.sessao === sessao.identificador && item.pessoa === contexto.usuario);
              return <tr key={sessao.identificador}><td>{sessao.disciplina}</td><td>{new Date(sessao.inicio).toLocaleDateString('pt-BR')}</td><td>{contexto.campus.find((c) => c.identificador === sessao.campus)?.nome ?? '—'}</td><td>{sessao.cancelada ? 'Cancelada' : falta ? 'Falta registrada' : 'Sem falta registrada'}</td></tr>;
            })}
          </tbody></table></div>
        </>}
        {!sessoesFiltradas.length && <p className="empty">Nenhuma sessão encontrada para os filtros selecionados</p>}
      </section>
    </>
  );
}

interface AutorizacoesSessao {
  registrar?: boolean;
}
