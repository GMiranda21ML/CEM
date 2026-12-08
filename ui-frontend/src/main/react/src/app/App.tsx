import { Link, Outlet, useLocation, useNavigate } from 'react-router';
import { useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { NotificacoesProvider, sair, useAutenticacao } from '../d5';
import { Notificacoes } from '../d5/bootstrap/Notificacoes';
import { ReautenticacaoProvider } from '../d5/bootstrap/ReautenticacaoProvider';
import { consultaNotificacoes } from './comunicacao/notificacao/api';

function SinoNotificacoes() {
  const { data } = useQuery({ ...consultaNotificacoes(true), refetchInterval: 60_000 });
  const naoLidas = data?.resultado.total ?? 0;

  return (
    <Link to="/comunicacao/notificacao/pesquisa" className="button button-ghost button-small" title="Notificações">
      🔔{naoLidas > 0 ? ` ${naoLidas}` : ''}
    </Link>
  );
}

function ItemMenu({ caminho, children }: { caminho: string; children: string }) {
  const { pathname, hash } = useLocation();
  const [rota, fragmento] = caminho.split('#');
  const ativo = pathname.startsWith(rota) && (!fragmento || hash === `#${fragmento}`);
  useEffect(() => {
    if (!fragmento || hash !== `#${fragmento}`) return;
    requestAnimationFrame(() => document.getElementById(fragmento)?.scrollIntoView({ behavior: 'smooth' }));
  }, [fragmento, hash, pathname]);
  return (
    <Link className={`nav-item${ativo ? ' active' : ''}`} to={caminho}>
      <span className="nav-label">{children}</span>
    </Link>
  );
}

function iniciais(email: string): string {
  return email.slice(0, 2).toUpperCase();
}

export function App() {
  const { autenticado, usuario, autorizacoes, autorizacoesDe } = useAutenticacao();
  const navegar = useNavigate();

  async function aoSair() {
    await sair();
    navegar('/login');
  }

  return (
    <NotificacoesProvider>
      <ReautenticacaoProvider>
        <div className="app-shell">
          <aside className="sidebar" aria-label="Menu lateral">
            <Link to="/" className="brand">
              <span className="brand-mark" aria-hidden="true">
                C<span>✦</span>
              </span>
              <span>
                <strong>CEM</strong>
                <small>Monitoria &amp; Mentoria</small>
              </span>
            </Link>

            <nav id="main-nav" aria-label="Telas do sistema">
              {!autenticado && (
                <>
                  <div className="nav-group">Acesso</div>
                  <ItemMenu caminho="/login">Entrar</ItemMenu>
                  <ItemMenu caminho="/criar-conta">Criar conta de aluno</ItemMenu>
                  <ItemMenu caminho="/convite">Tenho um convite</ItemMenu>
                  <ItemMenu caminho="/comunicacao/certificado/validacao">Validar certificado</ItemMenu>
                </>
              )}

              {autenticado && autorizacoes.includes('ADMINISTRADOR') && (
                <>
                  <div className="nav-group">Área do administrador</div>
                  <ItemMenu caminho="/acesso/coordenadores">Coordenadores</ItemMenu>
                </>
              )}

              {autenticado && autorizacoes.includes('COORDENADOR') && (
                <>
                  <div className="nav-group">Área do coordenador</div>
                  <ItemMenu caminho="/acesso/usuarios">Usuários e acessos</ItemMenu>
                  {autorizacoesDe('campus')?.buscar && (
                    <ItemMenu caminho="/acesso/campus/pesquisa">Campus</ItemMenu>
                  )}
                  {autorizacoesDe('curso')?.buscar && <ItemMenu caminho="/acesso/curso/pesquisa">Cursos</ItemMenu>}
                  {autorizacoesDe('disciplina')?.buscar && <ItemMenu caminho="/acesso/disciplina/pesquisa">Disciplinas e áreas</ItemMenu>}
                  {(autorizacoesDe('certificado') as { emitir?: boolean } | undefined)?.emitir && (
                    <ItemMenu caminho="/comunicacao/certificado/emissao">Emitir certificados</ItemMenu>
                  )}
                </>
              )}

              {autenticado && (
                <>
                  <div className="nav-group">Geral</div>
                  <ItemMenu caminho="/inicio">Início</ItemMenu>
                  {(autorizacoesDe('certificado') as { consultarProprios?: boolean } | undefined)?.consultarProprios && (
                    <ItemMenu caminho="/comunicacao/certificado/meus">Meus certificados</ItemMenu>
                  )}
                  <ItemMenu caminho="/comunicacao/certificado/validacao">Validar certificado</ItemMenu>
                  {autorizacoesDe('notificacao')?.buscar && (
                    <ItemMenu caminho="/comunicacao/notificacao/pesquisa">Notificações</ItemMenu>
                  )}
                  {(autorizacoesDe('notificacao') as { enviarManual?: boolean } | undefined)?.enviarManual && (
                    <ItemMenu caminho="/comunicacao/notificacao/enviar">Enviar notificação</ItemMenu>
                  )}
                  {autorizacoesDe('material')?.buscar && (
                    <ItemMenu caminho="/monitoria/material/pesquisa">Materiais</ItemMenu>
                  )}
                  {autorizacoesDe('faq')?.buscar && (
                    <ItemMenu caminho="/comunicacao/faq/pesquisa">
                      {autorizacoesDe('faq')?.incluir ? 'FAQ' : 'Ajuda (FAQ)'}
                    </ItemMenu>
                  )}
                  {autorizacoesDe('aviso')?.buscar && autorizacoesDe('aviso')?.alterar && (
                    <ItemMenu caminho="/comunicacao/aviso/pesquisa">Gerenciamento de avisos</ItemMenu>
                  )}
                  {(autorizacoesDe('sessao')?.buscar || autorizacoes.includes('ALUNO')) && (
                    <ItemMenu caminho="/monitoria/sessao/pesquisa">
                      {autorizacoes.includes('COORDENADOR') ? 'Acompanhamento de sessões' : 'Minhas sessões'}
                    </ItemMenu>
                  )}
                  {autorizacoesDe('avaliacao')?.buscar && (
                    <ItemMenu caminho="/monitoria/avaliacao/painel">Avaliar sessões</ItemMenu>
                  )}
                  {autorizacoesDe('disponibilidade')?.incluir && (
                    <ItemMenu caminho="/monitoria/sessao/pesquisa#disponibilidade">Minha disponibilidade</ItemMenu>
                  )}
                  {autorizacoesDe('falta')?.buscar &&
                    (autorizacoes.includes('ALUNO') || autorizacoes.includes('PROFESSOR')) && (
                      <ItemMenu caminho="/monitoria/falta/pesquisa">Faltas e reposição</ItemMenu>
                    )}
                  {autorizacoesDe('alerta')?.buscar && (
                    <ItemMenu caminho="/monitoria/alerta/pesquisa">Alertas de faltas</ItemMenu>
                  )}
                  {autorizacoesDe('selecao')?.buscar && (
                    <ItemMenu caminho="/monitoria/selecao/pesquisa">Seleções de monitoria</ItemMenu>
                  )}
                  {autorizacoesDe('candidatura')?.buscar &&
                    ((autorizacoesDe('candidatura') as { aprovar?: boolean } | undefined)?.aprovar ? (
                      <ItemMenu caminho="/monitoria/candidatura/avaliacao">
                        Avaliar candidaturas
                      </ItemMenu>
                    ) : (
                      <ItemMenu caminho="/monitoria/candidatura/pesquisa">Candidaturas</ItemMenu>
                    ))}
                  {autorizacoesDe('acompanhamento')?.buscar && (
                    <>
                      <ItemMenu caminho="/monitoria/acompanhamento/pesquisa">
                        {autorizacoes.includes('COORDENADOR') ? 'Acompanhamento de progresso' : 'Acompanhamentos'}
                      </ItemMenu>
                      <ItemMenu caminho="/monitoria/acompanhamento/relatorios">
                        {(autorizacoesDe('acompanhamento') as {
                          abrir?: boolean;
                          editarMetas?: boolean;
                        } | undefined)?.abrir ||
                        (autorizacoesDe('acompanhamento') as {
                          abrir?: boolean;
                          editarMetas?: boolean;
                        } | undefined)?.editarMetas ||
                        autorizacoes.includes('COORDENADOR')
                          ? 'Relatórios de desempenho'
                          : 'Meu desempenho'}
                      </ItemMenu>
                    </>
                  )}
                  {autorizacoesDe('feedback')?.buscar && (
                    <ItemMenu caminho="/monitoria/feedback/pesquisa">
                      Feedback por sessão
                    </ItemMenu>
                  )}
                </>
              )}
            </nav>

            <div className="sidebar-bottom">CEM · Central de Monitoria e Mentoria</div>
          </aside>

          <div className="main-panel">
            <header className="topbar">
              <div className="topbar-context">
                <strong>CEM</strong>
              </div>
              <div className="topbar-right">
                {autenticado ? (
                  <>
                    {autorizacoesDe('notificacao')?.buscar && <SinoNotificacoes />}
                    <div className="user-chip" title="Usuário logado">
                      <span className="avatar">{iniciais(usuario ?? '')}</span>
                      <span className="user-meta">
                        <strong>{usuario}</strong>
                      </span>
                    </div>
                    <button
                      className="button button-ghost button-small"
                      type="button"
                      onClick={aoSair}
                    >
                      Sair
                    </button>
                  </>
                ) : (
                  <Link to="/login" className="button button-secondary button-small">
                    Entrar
                  </Link>
                )}
              </div>
            </header>
            <Notificacoes />
            <main>
              <Outlet />
            </main>
            <footer className="site-footer">
              <span>CEM · Central de Monitoria e Mentoria</span>
            </footer>
          </div>
        </div>
      </ReautenticacaoProvider>
    </NotificacoesProvider>
  );
}
