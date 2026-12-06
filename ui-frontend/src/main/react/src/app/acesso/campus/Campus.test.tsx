import { Suspense } from 'react';
import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { clienteConsultas, NotificacoesProvider } from '../../../d5';
import { Campus } from './Campus';

function montar() {
  render(
    <QueryClientProvider client={clienteConsultas}>
      <MemoryRouter>
        <NotificacoesProvider>
          <Suspense fallback="Carregando"><Campus /></Suspense>
        </NotificacoesProvider>
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

afterEach(() => {
  clienteConsultas.clear();
  vi.unstubAllGlobals();
});

it('cadastra, lista e inativa campus', async () => {
  const fetchMock = vi.fn(async (_url: string, opcoes?: RequestInit) => {
    if (opcoes?.method === 'POST') return new Response(null, { status: 204 });
    return Response.json({
      resultado: {
        projecoes: [{
          identificador: '1',
          instituicao: 'cem.edu.br',
          nome: 'Campus Recife',
          endereco: 'Av. Cais do Apolo, 77',
          situacao: 'ATIVO',
        }],
        total: 1,
      },
    });
  });
  vi.stubGlobal('fetch', fetchMock);
  montar();

  expect(await screen.findByText('Campus Recife')).toBeInTheDocument();
  expect(screen.getByText('Av. Cais do Apolo, 77')).toBeInTheDocument();

  await userEvent.type(screen.getByLabelText('Nome *'), 'Campus Petrolina');
  await userEvent.type(screen.getByLabelText('Endereço'), 'Rua do Sol, 10');
  await userEvent.click(screen.getByRole('button', { name: 'Cadastrar' }));

  await waitFor(() => expect(fetchMock).toHaveBeenCalledWith(
    '/backend/acesso/campus/cadastrar',
    expect.objectContaining({
      method: 'POST',
      body: JSON.stringify({ nome: 'Campus Petrolina', endereco: 'Rua do Sol, 10' }),
    }),
  ));

  await userEvent.click(screen.getByRole('button', { name: 'Inativar' }));
  await waitFor(() => expect(fetchMock).toHaveBeenCalledWith(
    '/backend/acesso/campus/1/inativar',
    expect.objectContaining({ method: 'POST' }),
  ));
});
