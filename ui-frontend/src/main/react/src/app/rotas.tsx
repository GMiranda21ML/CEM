import { createBrowserRouter, Navigate } from 'react-router';
import { exigirAutenticacao, RotaProtegida } from '../d5';
import { ErroRota } from '../d5/bootstrap/ErroRota';
import { App } from './App';

export const rotas = [
  {
    path: '/',
    Component: App,
    // Caminhos que não correspondem a nenhuma rota
    ErrorBoundary: ErroRota,
    children: [
      {
        path: 'login',
        lazy: async () => ({ Component: (await import('./login/Login')).Login }),
      },
      {
        path: 'criar-conta',
        lazy: async () => ({ Component: (await import('./criar-conta/CriarConta')).CriarConta }),
      },
      {
        path: 'convite',
        lazy: async () => ({
          Component: (await import('./convite/TenhoUmConvite')).TenhoUmConvite,
        }),
      },
      {
        path: 'comunicacao/certificado/validacao',
        lazy: async () => ({
          Component: (await import('./comunicacao/certificado/ValidarCertificado')).ValidarCertificado,
        }),
      },
      {
        // Adicione aqui as rotas de cada agregado, dentro desta rota protegida.
        Component: RotaProtegida,
        // Erros dos loaders das rotas filhas, exibidos dentro do layout, com o menu
        ErrorBoundary: ErroRota,
        loader: exigirAutenticacao,
        children: [
          {
            path: 'comunicacao/certificado/emissao',
            lazy: async () => {
              const modulo = await import('./comunicacao/certificado/EmitirCertificado');
              return { Component: modulo.EmitirCertificado, loader: modulo.loader };
            },
          },
          {
            path: 'comunicacao/certificado/meus',
            lazy: async () => {
              const modulo = await import('./comunicacao/certificado/MeusCertificados');
              return { Component: modulo.MeusCertificados, loader: modulo.loader };
            },
          },
          {
            path: 'comunicacao/faq/pesquisa',
            lazy: async () => {
              const modulo = await import('./comunicacao/faq/Faq');
              return { Component: modulo.Faq, loader: modulo.loader };
            },
          },
          {
            path: 'comunicacao/aviso/pesquisa',
            lazy: async () => {
              const modulo = await import('./comunicacao/aviso/MuralDeAvisos');
              return { Component: modulo.MuralDeAvisos, loader: modulo.loader };
            },
          },
          {
            path: 'comunicacao/notificacao/pesquisa',
            lazy: async () => {
              const modulo = await import('./comunicacao/notificacao/Notificacoes');
              return { Component: modulo.Notificacoes, loader: modulo.loader };
            },
          },
          {
            path: 'comunicacao/notificacao/enviar',
            lazy: async () => ({
              Component: (await import('./comunicacao/notificacao/EnviarNotificacao')).EnviarNotificacao,
            }),
          },
          {
            path: 'monitoria/material/pesquisa',
            lazy: async () => {
              const modulo = await import('./monitoria/material/Materiais');
              return { Component: modulo.Materiais, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/falta/pesquisa',
            lazy: async () => {
              const modulo = await import('./monitoria/falta/FaltasEReposicao');
              return { Component: modulo.FaltasEReposicao, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/alerta/pesquisa',
            lazy: async () => {
              const modulo = await import('./monitoria/alerta/AlertasDeFaltas');
              return { Component: modulo.AlertasDeFaltas, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/sessao/pesquisa',
            lazy: async () => {
              const modulo = await import('./monitoria/sessao/MinhasSessoes');
              return { Component: modulo.MinhasSessoes, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/disponibilidade/pesquisa',
            lazy: async () => {
              const modulo = await import('./monitoria/disponibilidade/MinhaDisponibilidade');
              return { Component: modulo.MinhaDisponibilidade, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/avaliacao/painel',
            lazy: async () => {
              const modulo = await import('./monitoria/avaliacao/AvaliarSessoes');
              return { Component: modulo.AvaliarSessoes, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/selecao/pesquisa',
            lazy: async () => {
              const modulo = await import('./monitoria/selecao/MinhasSelecoes');
              return { Component: modulo.MinhasSelecoes, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/candidatura/pesquisa',
            lazy: async () => {
              const modulo = await import('./monitoria/candidatura/SelecoesDeMonitoria');
              return { Component: modulo.SelecoesDeMonitoria, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/candidatura/avaliacao',
            lazy: async () => {
              const modulo = await import('./monitoria/candidatura/AvaliarCandidaturas');
              return { Component: modulo.AvaliarCandidaturas, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/acompanhamento/pesquisa',
            lazy: async () => {
              const modulo = await import('./monitoria/acompanhamento/Acompanhamentos');
              return { Component: modulo.Acompanhamentos, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/acompanhamento/relatorios',
            lazy: async () => {
              const modulo = await import('./monitoria/acompanhamento/RelatoriosDeDesempenho');
              return { Component: modulo.RelatoriosDeDesempenho, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/acompanhamento/meu-desempenho',
            lazy: async () => {
              const modulo = await import('./monitoria/acompanhamento/RelatoriosDeDesempenho');
              return { Component: modulo.RelatoriosDeDesempenho, loader: modulo.loader };
            },
          },
          {
            path: 'monitoria/feedback/pesquisa',
            lazy: async () => {
              const modulo = await import('./monitoria/feedback/FeedbackDosAlunos');
              return { Component: modulo.FeedbackDosAlunos, loader: modulo.loader };
            },
          },
          { index: true, element: <Navigate to="/inicio" replace /> },
          {
            path: 'inicio',
            lazy: async () => {
              const modulo = await import('./inicio/Inicio');
              return { Component: modulo.Inicio, loader: modulo.loader };
            },
          },
          {
            path: 'acesso/coordenadores',
            lazy: async () => {
              const modulo = await import('./acesso/coordenadores/Coordenadores');
              return { Component: modulo.Coordenadores, loader: modulo.loader };
            },
          },
          {
            path: 'acesso/usuarios',
            lazy: async () => {
              const modulo = await import('./acesso/usuarios/UsuariosEAcessos');
              return { Component: modulo.UsuariosEAcessos, loader: modulo.loader };
            },
          },
          {
            path: 'acesso/campus/pesquisa',
            lazy: async () => {
              const modulo = await import('./acesso/campus/Campus');
              return { Component: modulo.Campus, loader: modulo.loader };
            },
          },
          {
            path: 'acesso/curso/pesquisa',
            lazy: async () => {
              const modulo = await import('./acesso/cursos/Cursos');
              return { Component: modulo.Cursos, loader: modulo.loader };
            },
          },
          {
            path: 'acesso/disciplina/pesquisa',
            lazy: async () => {
              const modulo = await import('./acesso/cursos/Disciplinas');
              return { Component: modulo.Disciplinas, loader: modulo.loader };
            },
          },
        ],
      },
    ],
  },
];

export const roteador = createBrowserRouter(rotas);
