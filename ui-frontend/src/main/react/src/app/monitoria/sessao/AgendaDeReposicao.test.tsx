import { Suspense } from 'react';
import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor, within } from '@testing-library/react';
import { MemoryRouter } from 'react-router';
import { clienteConsultas, NotificacoesProvider } from '../../../d5';
import { consultaAutenticacao, type Usuario } from '../../../d5/autenticacao';
import { AgendaDeReposicao } from './AgendaDeReposicao';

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
        { identificador: '132', nome: 'Monitor Teste', papel: 'ALUNO' },
        { identificador: '133', nome: 'Aluno Teste', papel: 'ALUNO' },
        { identificador: '134', nome: 'Outro Aluno', papel: 'ALUNO' },
      ],
    });
    if (endereco.includes('/alteracao')) return Response.json({
      agregado: { ...projecao, alunos: ['133'], respostas: [] },
    });
    const projecoes = endereco.includes('/sessao/pesquisa') ? [projecao] : [];
    return Response.json({ resultado: { projecoes, total: projecoes.length } });
  }));
  render(
    <QueryClientProvider client={clienteConsultas}>
      <MemoryRouter>
        <NotificacoesProvider>
          <Suspense fallback="Carregando"><AgendaDeReposicao /></Suspense>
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
