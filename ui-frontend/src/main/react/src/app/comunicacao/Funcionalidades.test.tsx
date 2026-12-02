import { Suspense } from 'react';
import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { clienteConsultas, NotificacoesProvider } from '../../d5';
import { consultaAutenticacao, type Usuario } from '../../d5/autenticacao';
import { Faq } from './faq/Faq';
import { MuralDeAvisos } from './aviso/MuralDeAvisos';

function preparar(coordenador: boolean) {
  clienteConsultas.setQueryData<Usuario | null>(consultaAutenticacao.queryKey, () => ({
    usuario: 'pessoa@cem.edu.br',
    autorizacoes: [coordenador ? 'COORDENADOR' : 'ALUNO'],
    faq: { incluir: coordenador, buscar: true, alterar: coordenador, excluir: coordenador },
    aviso: {
      incluir: false,
      buscar: true,
      alterar: coordenador,
      excluir: coordenador,
      publicar: coordenador,
      alternar: coordenador,
    },
  }));
  const fetchMock = vi.fn(async (url: string, opcoes?: RequestInit) => {
    if (opcoes?.method === 'POST') return new Response(null, { status: 204 });
    const projecoes = url.includes('/faq/')
      ? [
          {
            identificador: '1',
            pergunta: 'Como participar?',
            resposta: 'Consulte as sessões.',
            ativo: true,
          },
        ]
      : [];
    return Response.json({ resultado: { projecoes, total: projecoes.length } });
  });
  vi.stubGlobal('fetch', fetchMock);
  return fetchMock;
}

function montar(componente: React.ReactNode) {
  render(
    <QueryClientProvider client={clienteConsultas}>
      <MemoryRouter>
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

it.each([true, false])('exclui definitivamente aviso com situação ativa %s e atualiza o mural', async (ativo) => {
  preparar(true);
  let excluido = false;
  const fetchMock = vi.fn(async (url: string, opcoes?: RequestInit) => {
    if (opcoes?.method === 'POST' && url.endsWith('/excluir')) {
      excluido = true;
      return new Response(null, { status: 204 });
    }
    const projecoes = excluido ? [] : [{ identificador: '7', titulo: 'Aviso de teste', texto: 'Conteúdo', ativo, validade: '2099-12-31', publicadoEm: '2026-12-01T10:00:00' }];
    return Response.json({ resultado: { projecoes, total: projecoes.length } });
  });
  vi.stubGlobal('fetch', fetchMock);
  montar(<MuralDeAvisos />);
  await userEvent.click(await screen.findByRole('button', { name: 'Excluir' }));
  expect(await screen.findByText('Nenhum aviso')).toBeInTheDocument();
  expect(screen.queryByText('Aviso de teste')).not.toBeInTheDocument();
  expect(fetchMock).toHaveBeenCalledWith('/backend/comunicacao/aviso/7/excluir', expect.objectContaining({ method: 'POST' }));
});

it('permite ao aluno consultar o FAQ e enviar dúvida sem controles de gestão', async () => {
  const fetchMock = preparar(false);
  montar(<Faq />);
  expect(await screen.findByText('Como participar?')).toBeInTheDocument();
  expect(screen.queryByRole('button', { name: 'Cadastrar' })).not.toBeInTheDocument();
  await userEvent.type(screen.getByLabelText('Sua pergunta *'), 'Como confirmar minha presença?');
  await userEvent.click(screen.getByRole('button', { name: 'Enviar pergunta' }));
  await waitFor(() =>
    expect(fetchMock).toHaveBeenCalledWith(
      '/backend/comunicacao/pergunta/enviar',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({ texto: 'Como confirmar minha presença?' }),
      }),
    ),
  );
});

it.each(['COORDENADOR', 'PROFESSOR'])('permite ao perfil %s cadastrar pergunta e resposta com situação ativa', async (perfil) => {
  const fetchMock = preparar(true);
  clienteConsultas.setQueryData<Usuario | null>(consultaAutenticacao.queryKey, (atual) =>
    atual ? { ...atual, autorizacoes: [perfil] } : atual,
  );
  montar(<Faq />);
  await screen.findByRole('heading', { name: 'Gerenciar FAQ' });
  expect(screen.queryByRole('button', { name: 'Enviar pergunta' })).not.toBeInTheDocument();
  await userEvent.type(screen.getByLabelText('Pergunta *'), 'Onde ocorre a monitoria?');
  await userEvent.type(screen.getByLabelText('Resposta *'), 'No Campus Central.');
  await userEvent.click(screen.getByRole('button', { name: 'Cadastrar' }));
  await waitFor(() =>
    expect(fetchMock).toHaveBeenCalledWith(
      '/backend/comunicacao/faq/incluir',
      expect.objectContaining({
        method: 'POST',
        body: JSON.stringify({
          pergunta: 'Onde ocorre a monitoria?',
          resposta: 'No Campus Central.',
          ativo: true,
          identificador: null,
        }),
      }),
    ),
  );
});

it('exibe mural ao aluno sem permitir publicação', async () => {
  preparar(false);
  montar(<MuralDeAvisos />);
  expect(await screen.findByRole('heading', { name: 'Mural de avisos' })).toBeInTheDocument();
  expect(screen.queryByRole('button', { name: '+ Novo aviso' })).not.toBeInTheDocument();
  expect(screen.getByText('Nenhum aviso')).toBeInTheDocument();
  expect(screen.queryByRole('button', { name: /^(Ativar|Inativar)$/ })).not.toBeInTheDocument();
});

it('solicita nova validade ao ativar um aviso expirado considerado inativo', async () => {
  preparar(true);
  let aviso = {
    identificador: '7',
    titulo: 'Feriado',
    texto: 'Texto',
    validade: '2020-11-14',
    ativo: false,
    publicadoEm: '2020-11-01T10:00:00',
  };
  const fetchMock = vi.fn(async (_url: string, opcoes?: RequestInit) => {
    if (opcoes?.method === 'POST') {
      aviso = JSON.parse(String(opcoes.body));
      return new Response(null, { status: 204 });
    }
    return Response.json({ resultado: { total: 1, projecoes: [aviso] } });
  });
  vi.stubGlobal('fetch', fetchMock);
  montar(<MuralDeAvisos />);
  expect(await screen.findByText('Inativo', { selector: 'span' })).toBeInTheDocument();
  await userEvent.click(screen.getByRole('button', { name: 'Ativar' }));
  expect(screen.getByRole('heading', { name: 'Reativar aviso' })).toBeInTheDocument();
  await userEvent.clear(screen.getByLabelText('Data de validade *'));
  await userEvent.type(screen.getByLabelText('Data de validade *'), '2099-12-31');
  await userEvent.click(screen.getByRole('button', { name: 'Salvar e ativar' }));
  expect(await screen.findByRole('button', { name: 'Inativar' })).toBeInTheDocument();
  expect(aviso.ativo).toBe(true);
  expect(aviso.validade).toBe('2099-12-31');
  expect(aviso.publicadoEm).toBe('2020-11-01T10:00:00');
});

it.each(['monitor', 'professor', 'coordenador'])(
  'permite ao %s editar, inativar e reativar avisos',
  async () => {
    preparar(false);
    clienteConsultas.setQueryData<Usuario | null>(consultaAutenticacao.queryKey, (atual) =>
      atual
        ? {
            ...atual,
            aviso: {
              incluir: false,
              buscar: true,
              alterar: true,
              excluir: false,
              publicar: true,
              alternar: true,
            },
          }
        : atual,
    );
    let ativo = true;
    const fetchMock = vi.fn(async (url: string, opcoes?: RequestInit) => {
      if (opcoes?.method === 'POST') {
        if (url.endsWith('/alternar')) ativo = !ativo;
        return new Response(null, { status: 204 });
      }
      return Response.json({
        resultado: {
          total: 1,
          projecoes: [
            {
              identificador: '7',
              titulo: 'Encontro de monitoria',
              texto: 'Aviso aos participantes',
              ativo,
              validade: '2099-12-31',
              publicadoEm: '2026-12-01T10:00:00',
            },
          ],
        },
      });
    });
    vi.stubGlobal('fetch', fetchMock);
    montar(<MuralDeAvisos />);
    await userEvent.click(await screen.findByRole('button', { name: 'Inativar' }));
    expect(await screen.findByRole('button', { name: 'Ativar' })).toBeInTheDocument();
    expect(
      screen.getByRole('button', { name: 'Editar Encontro de monitoria' }),
    ).toBeInTheDocument();
    await userEvent.click(screen.getByRole('button', { name: 'Ativar' }));
    expect(await screen.findByRole('button', { name: 'Inativar' })).toBeInTheDocument();
    expect(fetchMock).toHaveBeenCalledWith(
      '/backend/comunicacao/aviso/7/alternar',
      expect.objectContaining({ method: 'POST' }),
    );
    await userEvent.click(screen.getByRole('button', { name: 'Editar Encontro de monitoria' }));
    await userEvent.clear(screen.getByLabelText('Título *'));
    await userEvent.type(screen.getByLabelText('Título *'), 'Encontro atualizado');
    await userEvent.click(screen.getByRole('button', { name: 'Salvar alterações' }));
    await waitFor(() =>
      expect(fetchMock).toHaveBeenCalledWith(
        '/backend/comunicacao/aviso/7/alterar',
        expect.objectContaining({
          method: 'POST',
          body: JSON.stringify({
            identificador: '7',
            titulo: 'Encontro atualizado',
            texto: 'Aviso aos participantes',
            ativo: true,
            validade: '2099-12-31',
            publicadoEm: '2026-12-01T10:00:00',
          }),
        }),
      ),
    );
  },
);

it.each(['monitor', 'professor'])(
  'permite ao %s publicar sem exigir permissão de edição',
  async () => {
    const fetchMock = preparar(false);
    clienteConsultas.setQueryData<Usuario | null>(consultaAutenticacao.queryKey, (atual) =>
      atual
        ? {
            ...atual,
            aviso: {
              incluir: false,
              buscar: true,
              alterar: false,
              excluir: false,
              publicar: true,
              alternar: false,
            },
          }
        : atual,
    );
    montar(<MuralDeAvisos />);
    await userEvent.click(await screen.findByRole('button', { name: '+ Novo aviso' }));
    await userEvent.type(screen.getByLabelText('Título *'), 'Encontro de monitoria');
    await userEvent.type(screen.getByLabelText('Texto *'), 'Aviso aos participantes.');
    await userEvent.click(screen.getByRole('button', { name: 'Publicar' }));
    await waitFor(() =>
      expect(fetchMock).toHaveBeenCalledWith(
        '/backend/comunicacao/aviso/publicar',
        expect.objectContaining({
          method: 'POST',
          body: expect.stringContaining('Encontro de monitoria'),
        }),
      ),
    );
  },
);
