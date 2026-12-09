import { Suspense } from 'react';
import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { clienteConsultas, NotificacoesProvider } from '../../../d5';
import { EmitirCertificado } from './EmitirCertificado';
import { MeusCertificados } from './MeusCertificados';
import { ValidarCertificado } from './ValidarCertificado';

function montar(componente: React.ReactNode, caminho = '/') {
  render(
    <QueryClientProvider client={clienteConsultas}>
      <MemoryRouter initialEntries={[caminho]}>
        <NotificacoesProvider>
          <Suspense fallback="Carregando">{componente}</Suspense>
        </NotificacoesProvider>
      </MemoryRouter>
    </QueryClientProvider>,
  );
}

afterEach(() => {
  clienteConsultas.clear();
  vi.unstubAllGlobals();
});

it('emite certificado usando beneficiário, disciplina e período selecionados', async () => {
  const fetchMock = vi.fn(async (url: string, opcoes?: RequestInit) => {
    if (opcoes?.method === 'POST') return Response.json({
      identificador: '9', codigo: 'CEM-VALIDO', beneficiario: '1', beneficiarioNome: 'Ana', tipo: 'ALUNO',
      disciplina: '2', disciplinaNome: 'Algoritmos', periodo: { inicio: '2026-08-01', fim: '2026-11-30' },
      quantidadeSessoes: 5, cargaHorariaMinutos: 300, emitidoEm: '2026-12-01T10:00:00',
    });
    if (url.includes('/certificado/pesquisa')) return Response.json({ resultado: { projecoes: [{
      identificador: '8', codigo: 'CEM-EMITIDO', beneficiario: '1', beneficiarioNome: 'Ana', tipo: 'ALUNO',
      disciplina: '2', disciplinaNome: 'Algoritmos', periodo: { inicio: '2026-08-01', fim: '2026-11-30' },
      quantidadeSessoes: 5, cargaHorariaMinutos: 300, emitidoEm: '2026-12-01T10:00:00',
    }], total: 1 } });
    if (url.includes('/usuario/')) return Response.json({ resultado: { projecoes: [{
      identificador: '1', nome: 'Ana', email: 'ana@aluno.cem.edu.br', papel: 'ALUNO', situacao: 'ATIVO',
      curso: 'Computação', campus: 'Central',
    }], total: 1 } });
    return Response.json({ resultado: { projecoes: [{
      identificador: '2', nome: 'Algoritmos', codigo: 'ALG1001', area: 'Computação', curso: '3',
      cursoNome: 'Computação', professor: '4', professorNome: 'Clara', exclusaoPermitida: false,
    }], total: 1 } });
  });
  vi.stubGlobal('fetch', fetchMock);
  montar(<EmitirCertificado />);

  expect(await screen.findByText('Certificados emitidos')).toBeInTheDocument();
  expect(await screen.findByRole('link', { name: 'Ver' })).toHaveAttribute(
    'href', '/comunicacao/certificado/validacao?codigo=CEM-EMITIDO',
  );
  await userEvent.type(screen.getByLabelText('Buscar'), 'Ana');
  await waitFor(() => expect(fetchMock).toHaveBeenCalledWith(
    expect.stringContaining('beneficiarioNome=Ana'),
    expect.objectContaining({ method: 'GET' }),
  ));

  await userEvent.selectOptions(await screen.findByLabelText('Beneficiário *'), '1');
  await userEvent.selectOptions(screen.getByLabelText('Disciplina *'), '2');
  await userEvent.type(screen.getByLabelText('Data inicial *'), '2026-08-01');
  await userEvent.type(screen.getByLabelText('Data final *'), '2026-11-30');
  await userEvent.click(screen.getByRole('button', { name: 'Emitir certificado' }));

  await waitFor(() => expect(fetchMock).toHaveBeenCalledWith(
    '/backend/comunicacao/certificado/emitir',
    expect.objectContaining({
      method: 'POST',
      body: JSON.stringify({
        beneficiario: '1', tipo: 'ALUNO', disciplina: '2',
        periodo: { inicio: '2026-08-01', fim: '2026-11-30' },
      }),
    }),
  ));
  expect(await screen.findByText(/código CEM-VALIDO/)).toBeInTheDocument();
});

it('lista somente os certificados do usuário autenticado', async () => {
  vi.stubGlobal('fetch', vi.fn(async () => Response.json({ projecoes: [{
    identificador: '9', codigo: 'CEM-VALIDO', beneficiario: '1', beneficiarioNome: 'Ana', tipo: 'ALUNO',
    disciplina: '2', disciplinaNome: 'Algoritmos', periodo: { inicio: '2026-08-01', fim: '2026-11-30' },
    quantidadeSessoes: 5, cargaHorariaMinutos: 300, emitidoEm: '2026-12-01T10:00:00',
  }], total: 1 })));
  montar(<MeusCertificados />);

  expect(await screen.findByText('Algoritmos')).toBeInTheDocument();
  expect(screen.getByText(/5 sessão/)).toBeInTheDocument();
  expect(screen.getByRole('link', { name: 'Validar' })).toHaveAttribute(
    'href', '/comunicacao/certificado/validacao?codigo=CEM-VALIDO',
  );
});

it('valida publicamente um certificado pelo código', async () => {
  const fetchMock = vi.fn(async () => Response.json({
    codigo: 'CEM-VALIDO', beneficiarioNome: 'Ana', tipo: 'ALUNO', disciplinaNome: 'Algoritmos',
    periodo: { inicio: '2026-08-01', fim: '2026-11-30' }, quantidadeSessoes: 5,
    cargaHorariaMinutos: 300, emissor: 'Emitido pela coordenação do CEM',
  }));
  vi.stubGlobal('fetch', fetchMock);
  montar(<ValidarCertificado />, '/comunicacao/certificado/validacao?codigo=CEM-VALIDO');

  await userEvent.click(screen.getByRole('button', { name: 'Validar certificado' }));

  expect(await screen.findByText('Certificado válido')).toBeInTheDocument();
  expect(screen.getByText('Ana')).toBeInTheDocument();
  expect(fetchMock).toHaveBeenCalledWith(
    '/backend/comunicacao/certificado/validacao/CEM-VALIDO',
    expect.objectContaining({ method: 'GET' }),
  );
});
