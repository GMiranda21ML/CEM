import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../../d5';

export type CampusSituacao = 'ATIVO' | 'INATIVO';

export interface CampusProjecao {
  identificador: string;
  instituicao: string;
  nome: string;
  endereco: string | null;
  situacao: CampusSituacao;
  quantidadeHorariosDisponibilidade: number;
}

interface PaginaCampus {
  resultado: {
    projecoes: CampusProjecao[];
    total: number;
  };
}

export interface FiltrosCampus {
  nome?: string;
  situacao?: CampusSituacao;
}

function parametros(filtros: FiltrosCampus): string {
  const busca = new URLSearchParams({ tamanhoPagina: '100' });
  if (filtros.nome) busca.set('nome', filtros.nome);
  if (filtros.situacao) busca.set('situacao', filtros.situacao);
  return busca.toString();
}

export const consultaCampi = (filtros: FiltrosCampus = {}) => queryOptions({
  queryKey: ['acesso', 'campus', filtros],
  queryFn: () => chamarApi<PaginaCampus>(`/backend/acesso/campus/pesquisa?${parametros(filtros)}`),
});

export const cadastrarCampus = (dados: { nome: string; endereco: string | null }) =>
  chamarApi('/backend/acesso/campus/cadastrar', { method: 'POST', corpo: dados });

export const alterarCampus = (campus: CampusProjecao, dados: { nome: string; endereco: string | null }) =>
  chamarApi(`/backend/acesso/campus/${campus.identificador}/alterar`, {
    method: 'POST',
    corpo: {
      identificador: campus.identificador,
      instituicao: campus.instituicao,
      nome: dados.nome,
      endereco: dados.endereco,
      situacao: campus.situacao,
    },
  });

export const inativarCampus = (identificador: string) =>
  chamarApi(`/backend/acesso/campus/${identificador}/inativar`, { method: 'POST' });

export const reativarCampus = (identificador: string) =>
  chamarApi(`/backend/acesso/campus/${identificador}/reativar`, { method: 'POST' });
