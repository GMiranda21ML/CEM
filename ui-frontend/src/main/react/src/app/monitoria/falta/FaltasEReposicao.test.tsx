import { Suspense } from 'react';
import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { clienteConsultas, NotificacoesProvider } from '../../../d5';
import { FaltasEReposicao } from './FaltasEReposicao';
import { consultaAutenticacao, type Usuario } from '../../../d5/autenticacao';
import type { Falta } from '../api';

const sessao = {
  identificador: '74',
  disciplina: 'Algoritmos e Programação',
  professor: '131',
  monitor: '132',
  campus: '87',
  sala: 'Laboratório 101',
  alunos: ['133'],
  inicio: '2020-11-17T10:00:00',
  fim: '2020-11-17T11:00:00',
  cancelada: false,
};
const falta: Falta = {
  identificador: '9',
  sessao: '74',
  pessoa: '133',
  papel: 'ALUNO',
  autor: '132',
  observacao: null,
  registradaEm: '2020-11-18T09:00:00',
  reposicao: null,
};

function preparar(
  registradas: Falta[],
  usuario = '132',
  fim = sessao.fim,
  outrasSessoes: (typeof sessao)[] = [],
) {
  clienteConsultas.setQueryData<Usuario | null>(consultaAutenticacao.queryKey, () => ({
    usuario: 'teste@cem.edu.br',
    autorizacoes: [usuario === '130' ? 'COORDENADOR' : usuario === '131' ? 'PROFESSOR' : 'ALUNO'],
  }));
  const sessaoAtual = { ...sessao, fim };
  let faltas = [...registradas];
  const fetchMock = vi.fn(async (endereco: string, opcoes?: RequestInit) => {
    const url = new URL(endereco, 'http://localhost');
    if (opcoes?.method === 'POST') {
      if (url.pathname.endsWith('/editar')) {
        const observacao = JSON.parse(String(opcoes.body)).observacao;
        faltas = faltas.map((f) =>
          url.pathname.endsWith(`/${f.identificador}/editar`) ? { ...f, observacao } : f,
        );
      }
      if (url.pathname.endsWith('/registrar'))
        faltas = [
          {
            ...falta,
            ...JSON.parse(String(opcoes.body)),
            autor: usuario,
          },
        ];
      return new Response(null, { status: 204 });
    }
    if (url.pathname.endsWith('/contexto'))
      return Response.json({
        usuario,
        campus: [{ identificador: '87', nome: 'Campus Central' }],
        pessoas: [
          { identificador: '132', nome: 'Monitor Teste', papel: 'ALUNO' },
          { identificador: '133', nome: 'Aluno Teste', papel: 'ALUNO' },
        ],
      });
    if (url.pathname.endsWith('/alteracao'))
      return Response.json({
        agregado: [sessaoAtual, ...outrasSessoes].find((s) =>
          url.pathname.endsWith(`/${s.identificador}/alteracao`),
        ),
      });
    if (url.pathname.endsWith('/sugestao'))
      return Response.json([
        { inicio: '2030-11-21T14:00:00', fim: '2030-11-21T15:00:00', campus: '87' },
      ]);
    const projecoes = url.pathname.includes('/falta/')
      ? url.searchParams.has('texto')
        ? faltas.filter((f) => f.observacao !== null)
        : faltas
      : [sessaoAtual, ...outrasSessoes];
    return Response.json({ resultado: { projecoes, total: projecoes.length } });
  });
  vi.stubGlobal('fetch', fetchMock);
  render(
    <QueryClientProvider client={clienteConsultas}>
      <MemoryRouter>
        <NotificacoesProvider>
          <Suspense fallback="Carregando">
            <FaltasEReposicao />
          </Suspense>
        </NotificacoesProvider>
      </MemoryRouter>
    </QueryClientProvider>,
  );
  return fetchMock;
}

afterEach(() => {
  clienteConsultas.clear();
  vi.unstubAllGlobals();
});

it('mostra ao aluno o relato do monitor e oculta a sessão que já possui falta', async () => {
  const relato: Falta = {
    ...falta,
    pessoa: '132',
    papel: 'MONITOR',
    autor: '133',
    observacao: 'não compareceu',
  };
  preparar([relato], '133', new Date(Date.now() - 86400000).toISOString());
  expect(await screen.findByText('não compareceu')).toBeInTheDocument();
  expect(screen.queryByLabelText('Sessão realizada *')).not.toBeInTheDocument();
  expect(screen.getByRole('button', { name: 'Editar falta de Monitor Teste' })).toBeInTheDocument();
  expect(screen.queryByRole('button', { name: 'Sugerir reposição' })).not.toBeInTheDocument();
  expect(screen.queryByText('Nenhuma falta')).not.toBeInTheDocument();
});

it('preserva o histórico do aluno após 30 dias sem oferecer novo relato', async () => {
  preparar(
    [{ ...falta, pessoa: '132', papel: 'MONITOR', autor: '133', observacao: 'Relato antigo' }],
    '133',
  );
  expect(await screen.findByText('Relato antigo')).toBeInTheDocument();
  expect(screen.queryByLabelText('Sessão realizada *')).not.toBeInTheDocument();
});

it('mostra à coordenação as faltas retornadas pelo backend sem oferecer agendamento', async () => {
  preparar([falta], '130');
  expect(await screen.findAllByText('Aluno Teste', { selector: 'td' })).toHaveLength(2);
  expect(screen.queryByText('Nenhuma falta registrada')).not.toBeInTheDocument();
  expect(screen.queryByRole('button', { name: 'Sugerir reposição' })).not.toBeInTheDocument();
});

it('atualiza faltas e totais depois de o aluno relatar ausência do monitor', async () => {
  const fetchMock = preparar([], '133', new Date(Date.now() - 86400000).toISOString());
  await screen.findByRole('option', { name: 'Monitor: Monitor Teste' });
  await userEvent.selectOptions(screen.getByLabelText('Quem faltou? *'), 'MONITOR|132');
  await userEvent.type(screen.getByLabelText('Observação'), 'Ausência relatada pelo aluno');
  await userEvent.click(screen.getByRole('button', { name: 'Registrar falta' }));
  expect(await screen.findByText('Ausência relatada pelo aluno')).toBeInTheDocument();
  expect(screen.queryByText('Nenhuma falta')).not.toBeInTheDocument();
  expect(fetchMock).toHaveBeenCalledWith(
    '/backend/monitoria/falta/registrar',
    expect.objectContaining({
      method: 'POST',
      body: JSON.stringify({
        sessao: '74',
        pessoa: '132',
        papel: 'MONITOR',
        observacao: 'Ausência relatada pelo aluno',
      }),
    }),
  );
});

it('mostra falta sem observação, seus participantes e a ação de reposição', async () => {
  preparar([falta]);
  const botao = await screen.findByRole('button', { name: 'Sugerir reposição' });
  const linha = botao.closest('tr')!;
  expect(within(linha).getByText('Aluno Teste')).toBeInTheDocument();
  expect(within(linha).getByText('Monitor Teste')).toBeInTheDocument();
  expect(within(linha).getByText('—')).toBeInTheDocument();
  expect(screen.queryByText('Nenhuma falta registrada')).not.toBeInTheDocument();
});

it('leva o foco ao formulário de edição e salva a observação da falta selecionada', async () => {
  const fetchMock = preparar([{ ...falta, observacao: 'Observação anterior' }]);
  await userEvent.click(await screen.findByRole('button', { name: 'Editar falta de Aluno Teste' }));
  expect(screen.getByRole('heading', { name: 'Editar falta' })).toBeInTheDocument();
  const campo = screen.getByLabelText('Observação');
  expect(campo).toHaveFocus();
  expect(campo).toHaveValue('Observação anterior');
  await userEvent.clear(campo);
  await userEvent.type(campo, 'Observação corrigida');
  await userEvent.click(screen.getByRole('button', { name: 'Salvar' }));
  expect(await screen.findByText('Observação corrigida', { selector: 'td' })).toBeInTheDocument();
  expect(fetchMock).toHaveBeenCalledWith(
    '/backend/monitoria/falta/9/editar',
    expect.objectContaining({
      method: 'POST',
      body: JSON.stringify({ observacao: 'Observação corrigida' }),
    }),
  );
});

it('atualiza a tabela depois de registrar uma falta sem observação', async () => {
  const fetchMock = preparar([]);
  await screen.findByText('Nenhuma falta registrada');
  await waitFor(() =>
    expect(screen.getByRole('option', { name: 'Aluno: Aluno Teste' })).toBeInTheDocument(),
  );
  await userEvent.selectOptions(screen.getByLabelText('Quem faltou? *'), 'ALUNO|133');
  await userEvent.click(screen.getByRole('button', { name: 'Registrar falta' }));
  expect(await screen.findByRole('button', { name: 'Sugerir reposição' })).toBeInTheDocument();
  expect(screen.queryByLabelText('Sessão realizada *')).not.toBeInTheDocument();
  expect(fetchMock).toHaveBeenCalledWith(
    '/backend/monitoria/falta/registrar',
    expect.objectContaining({
      method: 'POST',
      body: JSON.stringify({
        sessao: '74',
        pessoa: '133',
        papel: 'ALUNO',
        observacao: '',
      }),
    }),
  );
});

it.each(['133', '131', '132'])(
  'oculta a sessão com falta de outro autor para o usuário %s',
  async (usuario) => {
    const fetchMock = preparar(
      [{ ...falta, autor: usuario === '133' ? '131' : '133' }],
      usuario,
      new Date(Date.now() - 86400000).toISOString(),
    );
    await screen.findByText('Nenhuma sessão realizada sem falta registrada disponível com seu perfil.');
    expect(screen.queryByLabelText('Sessão realizada *')).not.toBeInTheDocument();
    expect(screen.queryByRole('button', { name: 'Registrar falta' })).not.toBeInTheDocument();
    expect(fetchMock.mock.calls.some(([, opcoes]) => opcoes?.method === 'POST')).toBe(false);
  },
);

it('mantém disponíveis as sessões sem falta registrada', async () => {
  preparar([falta], '131', sessao.fim, [{ ...sessao, identificador: '75' }]);
  const campo = await screen.findByLabelText('Sessão realizada *');
  expect(within(campo).getAllByRole('option')).toHaveLength(1);
  expect(campo).toHaveValue('75');
});

it('seleciona outra sessão disponível após registrar falta na sessão escolhida', async () => {
  preparar([], '131', sessao.fim, [{ ...sessao, identificador: '75' }]);
  await screen.findByRole('option', { name: 'Aluno: Aluno Teste' });
  const campo = screen.getByLabelText('Sessão realizada *');
  await userEvent.selectOptions(campo, '75');
  await screen.findByRole('option', { name: 'Aluno: Aluno Teste' });
  await userEvent.selectOptions(screen.getByLabelText('Quem faltou? *'), 'ALUNO|133');
  await userEvent.click(screen.getByRole('button', { name: 'Registrar falta' }));
  await waitFor(() => expect(campo).toHaveValue('74'));
  expect(within(campo).getAllByRole('option')).toHaveLength(1);
});

it('permite que o aluno registre falta de aluno da própria sessão', async () => {
  const fetchMock = preparar([], '133', new Date(Date.now() - 86400000).toISOString());
  await screen.findByRole('option', { name: 'Aluno: Aluno Teste' });
  await userEvent.selectOptions(screen.getByLabelText('Quem faltou? *'), 'ALUNO|133');
  await userEvent.click(screen.getByRole('button', { name: 'Registrar falta' }));
  await waitFor(() =>
    expect(fetchMock).toHaveBeenCalledWith(
      '/backend/monitoria/falta/registrar',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ sessao: '74', pessoa: '133', papel: 'ALUNO', observacao: '' }),
      }),
    ),
  );
});

it.each(['132', '131'])(
  'oferece ao responsável %s reposição por falta do monitor',
  async (usuario) => {
    preparar([{ ...falta, pessoa: '132', papel: 'MONITOR', autor: '133' }], usuario);
    await userEvent.click(await screen.findByRole('button', { name: 'Sugerir reposição' }));
    expect(await screen.findByRole('button', { name: /→ Agendar/ })).toBeInTheDocument();
  },
);

it('permite consultar e escolher uma sugestão a partir da falta registrada', async () => {
  const fetchMock = preparar([falta]);
  await userEvent.click(await screen.findByRole('button', { name: 'Sugerir reposição' }));
  await userEvent.click(await screen.findByRole('button', { name: /→ Agendar/ }));
  await waitFor(() =>
    expect(fetchMock).toHaveBeenCalledWith(
      '/backend/monitoria/falta/9/agendar',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({
          inicio: '2030-11-21T14:00:00',
          fim: '2030-11-21T15:00:00',
          campus: '87',
        }),
      }),
    ),
  );
});
