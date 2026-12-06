import { useSuspenseQuery } from '@tanstack/react-query';
import { useState } from 'react';
import { Link } from 'react-router';
import { clienteConsultas } from '../../../d5';
import { consultaMeusCertificados, type CertificadoTipo } from './api';

export async function loader() {
  await clienteConsultas.ensureQueryData(consultaMeusCertificados());
  return null;
}

function data(dataIso: string): string {
  return new Date(`${dataIso}T00:00:00`).toLocaleDateString('pt-BR');
}

function cargaHoraria(minutos: number): string {
  const horas = Math.floor(minutos / 60);
  const restantes = minutos % 60;
  if (horas === 0) return `${restantes} min`;
  if (restantes === 0) return `${horas} h`;
  return `${horas} h ${restantes} min`;
}

export function MeusCertificados() {
  const [tipo, definirTipo] = useState<CertificadoTipo | ''>('');
  const { data: pagina } = useSuspenseQuery(consultaMeusCertificados(tipo || undefined));

  return (
    <>
      <div className="page-header">
        <div>
          <div className="eyebrow">Área do aluno</div>
          <h1>Meus certificados</h1>
          <p>Consulte os certificados de participação e de atuação como monitor emitidos para você.</p>
        </div>
      </div>

      <section className="panel">
        <div className="toolbar">
          <div className="field">
            <label htmlFor="tipo-meus-certificados">Tipo</label>
            <select
              id="tipo-meus-certificados"
              value={tipo}
              onChange={(evento) => definirTipo(evento.target.value as CertificadoTipo | '')}
            >
              <option value="">Todos</option>
              <option value="ALUNO">Participação como aluno</option>
              <option value="MONITOR">Atuação como monitor</option>
            </select>
          </div>
        </div>

        {pagina.projecoes.length === 0 ? (
          <div className="empty">
            <span className="empty-icon" aria-hidden="true">◇</span>
            <strong>Nenhum certificado emitido para você</strong>
          </div>
        ) : (
          <div className="list-table-wrap">
            <table className="list-table">
              <thead>
                <tr>
                  <th>Certificado</th>
                  <th>Período</th>
                  <th>Participação</th>
                  <th>Emitido em</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {pagina.projecoes.map((certificado) => (
                  <tr key={certificado.identificador}>
                    <td>
                      <strong>{certificado.disciplinaNome}</strong>
                      <div className="subtext">
                        {certificado.tipo === 'ALUNO' ? 'Aluno' : 'Monitor'} · {certificado.codigo}
                      </div>
                    </td>
                    <td>{data(certificado.periodo.inicio)} a {data(certificado.periodo.fim)}</td>
                    <td>{certificado.quantidadeSessoes} sessão(ões) · {cargaHoraria(certificado.cargaHorariaMinutos)}</td>
                    <td>{new Date(certificado.emitidoEm).toLocaleDateString('pt-BR')}</td>
                    <td>
                      <Link
                        className="button button-ghost button-small"
                        to={`/comunicacao/certificado/validacao?codigo=${encodeURIComponent(certificado.codigo)}`}
                      >
                        Validar
                      </Link>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  );
}
