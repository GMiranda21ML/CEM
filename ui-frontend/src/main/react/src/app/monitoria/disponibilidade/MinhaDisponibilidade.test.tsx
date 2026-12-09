import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, within } from '@testing-library/react';
import { Suspense } from 'react';
import { MemoryRouter } from 'react-router';
import { clienteConsultas, NotificacoesProvider } from '../../../d5';
import { consultaAutenticacao, type Usuario } from '../../../d5/autenticacao';
import { MinhaDisponibilidade } from './MinhaDisponibilidade';

afterEach(() => {
  clienteConsultas.clear();
  vi.unstubAllGlobals();
});

it('exibe a semana agrupada por dia e informa o campus de cada horário', async () => {
  clienteConsultas.setQueryData<Usuario | null>(consultaAutenticacao.queryKey, () => ({
    usuario: 'monitor@cem.edu.br',
    autorizacoes: ['ALUNO'],
    disponibilidade: { incluir: true, buscar: true, alterar: true, excluir: true },
  }) as Usuario);
  vi.stubGlobal('fetch', vi.fn(async (url: string) => {
    if (url.includes('/contexto')) return Response.json({
      usuario: '10',
      cursoUsuario: 'Computação',
      campus: [{ identificador: '3', nome: 'Campus Centro' }],
      pessoas: [{ identificador: '10', nome: 'Monitora', papel: 'ALUNO', curso: 'Computação' }],
    });
    if (url.includes('/disciplinas-agenda')) return Response.json([
      { identificador: '4', codigo: 'CMP1001', nome: 'Algoritmos', cursoNome: 'Computação', cursoSigla: 'CC' },
    ]);
    if (url.includes('/disponibilidade/pesquisa')) return Response.json({ resultado: {
      projecoes: [{
        identificador: '8', disciplina: 'Algoritmos', monitor: '10', campus: '3',
        diaSemana: 1, inicio: '09:00:00', fim: '10:30:00',
      }],
      total: 1,
    } });
    return Response.json({ resultado: { projecoes: [], total: 0 } });
  }));

  render(
    <QueryClientProvider client={clienteConsultas}>
      <MemoryRouter>
        <NotificacoesProvider>
          <Suspense fallback="Carregando"><MinhaDisponibilidade /></Suspense>
        </NotificacoesProvider>
      </MemoryRouter>
    </QueryClientProvider>,
  );

  const segunda = await screen.findByRole('region', { name: 'Segunda' });
  expect(within(segunda).getByText('09:00–10:30')).toBeInTheDocument();
  expect(within(segunda).getByText('Campus Centro')).toBeInTheDocument();
  expect(screen.getByRole('region', { name: 'Terça' })).toHaveTextContent('Sem horários');
});
