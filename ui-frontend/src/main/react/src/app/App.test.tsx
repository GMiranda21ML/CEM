import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen } from '@testing-library/react';
import { createMemoryRouter } from 'react-router';
import { RouterProvider } from 'react-router/dom';
import { clienteConsultas } from '../d5';
import { rotas } from './rotas';

function renderizar(caminho: string) {
  const roteador = createMemoryRouter(rotas, { initialEntries: [caminho] });
  render(
    <QueryClientProvider client={clienteConsultas}>
      <RouterProvider router={roteador} />
    </QueryClientProvider>,
  );
  return roteador;
}

describe('App', () => {
  afterEach(() => {
    clienteConsultas.clear();
    vi.unstubAllGlobals();
  });

  it('envia o usuário anônimo para o login', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async () => new Response(null, { status: 401 })),
    );

    const roteador = renderizar('/inicio');

    expect(await screen.findByRole('heading', { name: 'Entrar no CEM' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/login');
    expect(roteador.state.location.search).toBe('?retorno=%2Finicio');
    expect(document.querySelector('.brand strong')).toHaveTextContent('CEM');
  });

  it('mostra o início para o usuário autenticado', async () => {
    vi.stubGlobal(
      'fetch',
      vi.fn(async (url: string) =>
        Response.json(
          url.includes('/aviso/')
            ? { resultado: { projecoes: [], total: 0 } }
            : {
                usuario: 'maria',
                autorizacoes: ['ALUNO'],
                aviso: { buscar: true, alterar: false },
                certificado: { buscar: false, consultarProprios: true, emitir: false },
              },
        ),
      ),
    );

    renderizar('/');

    expect(await screen.findByText('maria')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: 'Sair' })).toBeInTheDocument();
    expect(await screen.findByRole('heading', { name: 'Mural de avisos' })).toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Gerenciamento de avisos' })).not.toBeInTheDocument();
    expect(screen.queryByRole('link', { name: 'Mural de avisos' })).not.toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Meus certificados' })).toBeInTheDocument();
    expect(screen.getByRole('link', { name: 'Validar certificado' })).toBeInTheDocument();
  });

  it('mantém a validação de certificado pública', async () => {
    vi.stubGlobal('fetch', vi.fn(async () => new Response(null, { status: 401 })));

    const roteador = renderizar('/comunicacao/certificado/validacao');

    expect(await screen.findByRole('heading', { name: 'Validar certificado' })).toBeInTheDocument();
    expect(roteador.state.location.pathname).toBe('/comunicacao/certificado/validacao');
  });
});
