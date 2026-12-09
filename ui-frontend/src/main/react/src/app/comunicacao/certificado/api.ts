import { queryOptions } from '@tanstack/react-query';
import { chamarApi } from '../../../d5';

export type CertificadoTipo = 'ALUNO' | 'MONITOR';

export interface Periodo {
  inicio: string;
  fim: string;
}

export interface CertificadoProjecao {
  identificador: string;
  codigo: string;
  beneficiario: string;
  beneficiarioNome: string;
  tipo: CertificadoTipo;
  disciplina: string;
  disciplinaNome: string;
  periodo: Periodo;
  quantidadeSessoes: number;
  cargaHorariaMinutos: number;
  emitidoEm: string;
}

export interface CertificadoPublico {
  codigo: string;
  beneficiarioNome: string;
  tipo: CertificadoTipo;
  disciplinaNome: string;
  periodo: Periodo;
  quantidadeSessoes: number;
  cargaHorariaMinutos: number;
  emissor: string;
}

interface PaginaCertificados {
  projecoes: CertificadoProjecao[];
  total: number;
}

interface PesquisaCertificados {
  resultado: PaginaCertificados;
}

export const consultaCertificadosEmitidos = (beneficiarioNome = '') => queryOptions({
  queryKey: ['comunicacao', 'certificados', 'emitidos', beneficiarioNome],
  queryFn: () => {
    const parametros = new URLSearchParams({
      tamanhoPagina: '100',
      ordenacao: 'EMITIDO_EM',
      descendente: 'true',
    });
    if (beneficiarioNome.trim()) parametros.set('beneficiarioNome', beneficiarioNome.trim());
    return chamarApi<PesquisaCertificados>(`/backend/comunicacao/certificado/pesquisa?${parametros}`);
  },
});

export const consultaMeusCertificados = (tipo?: CertificadoTipo) => queryOptions({
  queryKey: ['comunicacao', 'certificados', 'meus', tipo],
  queryFn: () => {
    const parametros = new URLSearchParams({ tamanhoPagina: '100', ordenacao: 'EMITIDO_EM', descendente: 'true' });
    if (tipo) parametros.set('tipo', tipo);
    return chamarApi<PaginaCertificados>(`/backend/comunicacao/certificado/meus?${parametros}`);
  },
});

export const emitirCertificado = (dados: {
  beneficiario: string;
  tipo: CertificadoTipo;
  disciplina: string;
  inicio: string;
  fim: string;
}) => chamarApi<CertificadoProjecao>('/backend/comunicacao/certificado/emitir', {
  method: 'POST',
  corpo: {
    beneficiario: dados.beneficiario,
    tipo: dados.tipo,
    disciplina: dados.disciplina,
    periodo: { inicio: dados.inicio, fim: dados.fim },
  },
});

export const validarCertificado = (codigo: string) =>
  chamarApi<CertificadoPublico>(
    `/backend/comunicacao/certificado/validacao/${encodeURIComponent(codigo.trim().toUpperCase())}`,
  );
