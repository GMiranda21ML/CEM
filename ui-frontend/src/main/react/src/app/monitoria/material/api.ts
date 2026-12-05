import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../../d5';
import type { Pesquisa } from '../../comunicacao/api';

export interface MaterialProjecao {
  identificador: string;
  titulo: string;
  link: string;
  autorNome: string;
  criadoEm: string;
}

interface MaterialAgregado {
  identificador: string;
  sessao: string;
  autor: string;
  titulo: string;
  link: string;
  criadoEm: string;
}

interface AlteracaoRecurso {
  agregado: MaterialAgregado;
}

export function consultaMateriais(sessao: string) {
  return queryOptions({
    queryKey: ['monitoria', 'materiais', sessao],
    queryFn: () =>
      chamarApi<Pesquisa<MaterialProjecao>>(
        `/backend/monitoria/material/pesquisa?sessao=${encodeURIComponent(sessao)}&tamanhoPagina=100`,
      ),
  });
}

export function anexarMaterial(dados: { sessao: string; titulo: string; link: string }) {
  return chamarApi('/backend/monitoria/material/anexar', { method: 'POST', corpo: dados });
}

export async function editarMaterial(identificador: string, dados: { titulo: string; link: string }) {
  const { agregado } = await chamarApi<AlteracaoRecurso>(`/backend/monitoria/material/${identificador}/alteracao`);
  return chamarApi(`/backend/monitoria/material/${identificador}/alterar`, {
    method: 'POST',
    corpo: { ...agregado, titulo: dados.titulo, link: dados.link },
  });
}

export function excluirMaterial(identificador: string) {
  return chamarApi(`/backend/monitoria/material/${identificador}/excluir`, { method: 'POST' });
}
