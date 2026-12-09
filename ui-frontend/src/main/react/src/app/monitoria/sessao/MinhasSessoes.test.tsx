import { Suspense } from 'react';
import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { clienteConsultas, NotificacoesProvider } from '../../../d5';
import { consultaAutenticacao, type Usuario } from '../../../d5/autenticacao';
import { MinhasSessoes } from './MinhasSessoes';

afterEach(() => {
  clienteConsultas.clear();
  vi.unstubAllGlobals();
});

it.each(['133', '132'])('exibe a agenda do usuário %s com participantes apenas nos detalhes', async (usuario) => {
  clienteConsultas.setQueryData<Usuario | null>(consultaAutenticacao.queryKey, () => ({
    usuario: 'teste@aluno.cem.edu.br',
    autorizacoes: ['ALUNO'],
  }));
  const projecao = {
    identificador: '74', disciplina: 'Algoritmos e Programação',
    professor: '131', monitor: '132', campus: '87', sala: 'Laboratório 101',
    inicio: '2099-11-17T10:00:00', fim: '2099-11-17T11:00:00', cancelada: false,
  };
  vi.stubGlobal('fetch', vi.fn(async (endereco: string) => {
    if (endereco.includes('/contexto')) return Response.json({
      usuario, campus: [{ identificador: '87', nome: 'Campus de Teste' }],
      pessoas: [
        { identificador: '132', nome: 'Monitor Teste', papel: 'ALUNO', curso: 'Matemática' },
        { identificador: '133', nome: 'Aluno Teste', papel: 'ALUNO', curso: 'Computação' },
        { identificador: '134', nome: 'Outro Aluno', papel: 'ALUNO', curso: 'CC' },
      ],
    });
    if (endereco.includes('/alteracao')) return Response.json({
      agregado: { ...projecao, alunos: ['133'], respostas: [] },
    });
    if (endereco.includes('/disciplinas-agenda')) return Response.json([
      { identificador: '7', codigo: 'CMP1001', nome: 'Algoritmos e Programação', cursoNome: 'Computação', cursoSigla: 'CC' },
    ]);
    const projecoes = endereco.includes('/sessao/pesquisa') ? [projecao] : [];
    return Response.json({ resultado: { projecoes, total: projecoes.length } });
  }));
  render(
    <QueryClientProvider client={clienteConsultas}>
      <MemoryRouter>
        <NotificacoesProvider>
          <Suspense fallback="Carregando"><MinhasSessoes /></Suspense>
        </NotificacoesProvider>
      </MemoryRouter>
    </QueryClientProvider>,
  );
  expect(await screen.findByText('Algoritmos e Programação')).toBeInTheDocument();
  if (usuario === '133') {
    expect(await screen.findByRole('button', { name: 'Vou participar' })).toBeInTheDocument();
  } else {
    const convidados = screen.getByRole('combobox', { name: 'Adicionar aluno' });
    await waitFor(() => expect(within(convidados).getByRole('option', { name: 'Outro Aluno' })).toBeInTheDocument());
    expect(within(convidados).queryByRole('option', { name: 'Aluno Teste' })).not.toBeInTheDocument();
    expect(within(convidados).queryByRole('option', { name: 'Monitor Teste' })).not.toBeInTheDocument();
  }
});

it('filtra os alunos convidados pelo curso da disciplina selecionada', async () => {
  clienteConsultas.setQueryData<Usuario | null>(consultaAutenticacao.queryKey, () => ({
    usuario: 'coordenadora@cem.edu.br',
    autorizacoes: ['COORDENADOR'],
    sessao: { incluir: false, buscar: true, alterar: false, excluir: true, registrar: true },
  }) as Usuario);
  vi.stubGlobal('fetch', vi.fn(async (url: string) => {
    if (url.includes('/contexto')) return Response.json({
      usuario: '50',
      campus: [{ identificador: '3', nome: 'Campus Centro' }],
      pessoas: [
        { identificador: '1', nome: 'Monitor de Matemática', papel: 'ALUNO', curso: 'Matemática' },
        { identificador: '2', nome: 'Aluna de Computação', papel: 'ALUNO', curso: 'Computação' },
        { identificador: '3', nome: 'Aluno da sigla CC', papel: 'ALUNO', curso: 'CC' },
        { identificador: '4', nome: 'Aluno de Física', papel: 'ALUNO', curso: 'Física' },
        { identificador: '5', nome: 'Professora', papel: 'PROFESSOR' },
      ],
    });
    if (url.includes('/disciplinas-agenda')) return Response.json([
      { identificador: '7', codigo: 'CMP1001', nome: 'Algoritmos', cursoNome: 'Computação', cursoSigla: 'CC' },
    ]);
    return Response.json({ resultado: { projecoes: [], total: 0 } });
  }));

  render(
    <QueryClientProvider client={clienteConsultas}>
      <MemoryRouter>
        <NotificacoesProvider>
          <Suspense fallback="Carregando"><MinhasSessoes /></Suspense>
        </NotificacoesProvider>
      </MemoryRouter>
    </QueryClientProvider>,
  );

  const disciplina = await screen.findByRole('combobox', { name: 'Disciplina *' });
  await userEvent.selectOptions(disciplina, 'CMP1001');
  const alunos = screen.getByRole('listbox', { name: 'Alunos *' });
  expect(within(alunos).getByRole('option', { name: 'Aluna de Computação' })).toBeInTheDocument();
  expect(within(alunos).getByRole('option', { name: 'Aluno da sigla CC' })).toBeInTheDocument();
  expect(within(alunos).queryByRole('option', { name: 'Monitor de Matemática' })).not.toBeInTheDocument();
  expect(within(alunos).queryByRole('option', { name: 'Aluno de Física' })).not.toBeInTheDocument();
});
