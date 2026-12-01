import { Suspense } from 'react';
import { QueryClientProvider } from '@tanstack/react-query';
import { render, screen, waitFor, within } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { MemoryRouter } from 'react-router';
import { clienteConsultas, NotificacoesProvider } from '../../../d5';
import type { Avaliacao } from './api';
import { AvaliarSessoes } from './AvaliarSessoes';

const sessao = {
  sessao: '42',
  disciplina: 'Cálculo I',
  realizadaEm: '2026-11-29T14:00:00',
  perfil: 'MONITOR' as const,
};

const outraAvaliacao: Avaliacao = {
  identificador: '10',
  sessao: sessao.sessao,
  autorNome: 'Ana',
  perfil: 'ALUNO',
  nota: 5,
  comentario: 'Foi útil.',
  registradaEm: '2026-11-29T14:30:00',
};

afterEach(() => {
  clienteConsultas.clear();
  vi.unstubAllGlobals();
});

it('registra avaliação do monitor, move a sessão para o histórico e permite editar a própria nota', async () => {
  let minha: Avaliacao | null = null;
  const fetchMock = vi.fn(async (endereco: string, opcoes?: RequestInit) => {
    const { pathname } = new URL(endereco, 'http://localhost');
    if (opcoes?.method === 'POST') {
      const { nota, comentario } = JSON.parse(String(opcoes.body));
      minha = {
        ...outraAvaliacao,
        identificador: '11',
        disciplina: sessao.disciplina,
        autorNome: 'Rui',
        perfil: 'MONITOR',
        nota,
        comentario,
      };
      return new Response(null, { status: 204 });
    }
    if (pathname.endsWith('/painel')) {
      return Response.json({
        pendentes: minha ? [] : [sessao],
        avaliadas: { projecoes: minha ? [minha] : [], total: minha ? 1 : 0 },
      });
    }
    const projecoes = minha ? [outraAvaliacao, minha] : [outraAvaliacao];
    return Response.json({
      avaliacoes: { projecoes, total: projecoes.length },
      media: minha ? (outraAvaliacao.nota + minha.nota) / 2 : outraAvaliacao.nota,
      prazoAberto: true,
      minhaAvaliacao: minha,
    });
  });
  vi.stubGlobal('fetch', fetchMock);
  const usuario = userEvent.setup();
  render(
    <QueryClientProvider client={clienteConsultas}>
      <MemoryRouter>
        <NotificacoesProvider>
          <Suspense fallback="Carregando">
            <AvaliarSessoes />
          </Suspense>
        </NotificacoesProvider>
      </MemoryRouter>
    </QueryClientProvider>,
  );

  const titulo = await screen.findByRole('heading', { name: 'Cálculo I' });
  const cartaoPendente = within(titulo.closest('article')!);
  await usuario.click(cartaoPendente.getByText('Avaliar sessão'));
  expect(await cartaoPendente.findByText('Média da sessão: 5 de 5')).toBeInTheDocument();
  await usuario.selectOptions(cartaoPendente.getByLabelText('Nota'), '3');
  await usuario.click(cartaoPendente.getByRole('button', { name: 'Enviar avaliação' }));

  expect(await screen.findByText('Nenhuma sessão pendente.')).toBeInTheDocument();
  const historico = within(screen.getByRole('heading', { name: 'Sessões avaliadas' }).closest('section')!);
  expect(historico.getByText(/Sua nota: 3 de 5/)).toBeInTheDocument();
  await usuario.click(historico.getByText('Ver avaliações da sessão'));
  expect(await historico.findByText('Média da sessão: 4 de 5')).toBeInTheDocument();
  await usuario.click(historico.getByRole('button', { name: 'Editar minha avaliação' }));
  expect(historico.getByLabelText('Nota')).toHaveValue('3');
  await usuario.selectOptions(historico.getByLabelText('Nota'), '4');
  await usuario.type(historico.getByLabelText('Comentário (opcional)'), 'Atualizado');
  await usuario.click(historico.getByRole('button', { name: 'Salvar avaliação' }));

  await waitFor(() => expect(historico.getByText('Média da sessão: 4,5 de 5')).toBeInTheDocument());
  const postagens = fetchMock.mock.calls.filter(([, opcoes]) => opcoes?.method === 'POST');
  expect(postagens.map(([endereco]) => new URL(endereco, 'http://localhost').pathname)).toEqual([
    '/backend/monitoria/avaliacao/registrar',
    '/backend/monitoria/avaliacao/11/editar',
  ]);
});
