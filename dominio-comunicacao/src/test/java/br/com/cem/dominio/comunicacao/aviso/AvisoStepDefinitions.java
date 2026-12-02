package br.com.cem.dominio.comunicacao.aviso;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.usuario.*;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.comunicacao.aviso.spi.IAvisoRepositorio;
import br.com.cem.dominio.comunicacao.aviso.spi.IMonitorAvisoServico;
import br.com.cem.dominio.spi.IRelogioServico;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

import java.time.LocalDateTime;
import java.util.Optional;

public final class AvisoStepDefinitions {
	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final IAvisoRepositorio repositorio = mock(IAvisoRepositorio.class);
	private final IRelogioServico relogio = mock(IRelogioServico.class);
	private final IUsuarioRepositorio usuarios = mock(IUsuarioRepositorio.class);
	private final IMonitorAvisoServico monitores = mock(IMonitorAvisoServico.class);
	private final AvisoServico servico =
			new AvisoServico(seguranca, repositorio, relogio, usuarios, monitores);
	private final LocalDateTime agora = LocalDateTime.of(2026, 11, 13, 12, 0);
	private RuntimeException excecaoCapturada;
	private boolean visivelNoUltimoDia;
	private boolean visivelDepois;
	private Aviso publicado;
	private AvisoAutorizacoes autorizacoes;

	@Dado("o ambiente de aviso preparado")
	public void preparar() {
		when(relogio.agora()).thenReturn(agora);
		when(seguranca.possuiAutorizacao(Autorizacao.COORDENADOR.name())).thenReturn(true);
	}

	@Quando("publico um aviso com título de 101 caracteres")
	public void publicarTituloLongo() {
		capturar(() -> servico.publicar("x".repeat(101), "Texto", agora.toLocalDate()));
	}

	@Então("o aviso com título longo é recusado")
	public void verificarLimiteTitulo() {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
		verify(repositorio, never()).incluir(any());
	}

	@Quando("um aluno tenta publicar um aviso")
	public void publicarComoAluno() {
		when(seguranca.possuiAutorizacao(Autorizacao.COORDENADOR.name())).thenReturn(false);
		when(seguranca.possuiAutorizacao(Autorizacao.ALUNO.name())).thenReturn(true);
		prepararAluno();
		capturar(() -> servico.publicar("Título", "Texto", agora.toLocalDate()));
	}

	@Quando("publico um aviso como {string}")
	public void publicarComo(String perfil) {
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		if (perfil.equals("MONITOR")) {
			prepararMonitor();
		} else {
			when(seguranca.possuiAutorizacao(perfil)).thenReturn(true);
		}
		when(repositorio.incluir(any())).thenAnswer(chamada -> chamada.getArgument(0));
		publicado =
				servico.publicar(
						"Encontro de monitoria", "Aviso aos participantes", agora.toLocalDate());
	}

	@Então("o aviso é publicado")
	public void verificarPublicacao() {
		assertEquals("Encontro de monitoria", publicado.getTitulo());
		assertTrue(publicado.getAtivo());
		verify(repositorio).incluir(publicado);
	}

	@Quando("consulto as permissões do mural como monitor")
	public void consultarComoMonitor() {
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		prepararMonitor();
		autorizacoes = servico.criarAutorizacoes(Optional.empty());
	}

	@Então("posso publicar, editar e alternar avisos")
	public void verificarPermissoesMonitor() {
		assertTrue(autorizacoes.getPublicar());
		assertTrue(autorizacoes.getAlterar());
		assertTrue(autorizacoes.getAlternar());
	}

	@Quando("inativo e reativo um aviso como {string}")
	public void alternarComo(String perfil) {
		alternarAviso(perfil);
	}

	@Quando("excluo um aviso como {string}")
	public void excluirComo(String perfil) {
		publicarComo(perfil);
		var id = new AvisoIdentificador("1");
		when(repositorio.existePorIdentificador(id)).thenReturn(true);
		when(repositorio.buscarPorIdentificador(id)).thenReturn(publicado);
		servico.excluir(id);
	}

	@Então("o aviso é excluído do repositório")
	public void verificarExclusao() {
		verify(repositorio).excluir(new AvisoIdentificador("1"));
	}

	@Quando("um aluno tenta excluir um aviso")
	public void excluirComoAluno() {
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		when(seguranca.possuiAutorizacao(Autorizacao.ALUNO.name())).thenReturn(true);
		prepararAluno();
		capturar(() -> servico.excluir(new AvisoIdentificador("1")));
	}

	@Então("a exclusão sem autorização é recusada")
	public void verificarExclusaoRecusada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
		verify(repositorio, never()).excluir(any());
	}

	private void alternarAviso(String perfil) {
		publicarComo(perfil);
		var id = new AvisoIdentificador("1");
		when(repositorio.existePorIdentificador(id)).thenReturn(true);
		when(repositorio.buscarPorIdentificador(id)).thenAnswer(chamada -> publicado);
		doAnswer(chamada -> { publicado = chamada.getArgument(0); return null; })
				.when(repositorio).alterar(any());
		servico.alternar(id);
		assertFalse(publicado.getAtivo());
		assertTrue(servico.criarAutorizacoes(Optional.of(id)).getBuscar());
		assertFalse(publicado.visivel(agora.toLocalDate()));
		servico.alternar(id);
	}

	@Então("a situação é alternada preservando o conteúdo e a publicação")
	public void verificarAlternancia() {
		assertTrue(publicado.getAtivo());
		assertEquals("Encontro de monitoria", publicado.getTitulo());
		assertEquals("Aviso aos participantes", publicado.getTexto());
		assertEquals(agora.toLocalDate(), publicado.getValidade());
		assertEquals(agora, publicado.getPublicadoEm());
		verify(repositorio, times(2)).alterar(any());
	}

	@Quando("um aluno tenta inativar um aviso")
	public void alternarComoAluno() {
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		when(seguranca.possuiAutorizacao(Autorizacao.ALUNO.name())).thenReturn(true);
		prepararAluno();
		capturar(() -> servico.alternar(new AvisoIdentificador("1")));
	}

	@Então("a alternância sem autorização é recusada")
	public void verificarAlternanciaRecusada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
		verify(repositorio, never()).alterar(any());
	}

	private void prepararMonitor() {
		when(seguranca.possuiAutorizacao(Autorizacao.ALUNO.name())).thenReturn(true);
		prepararAluno();
		when(monitores.eMonitor(new UsuarioIdentificador("1"))).thenReturn(true);
	}

	@Quando("edito um aviso como {string}")
	public void editarComo(String perfil) {
		publicarComo(perfil);
		var id = new AvisoIdentificador("1");
		when(repositorio.existePorIdentificador(id)).thenReturn(true);
		when(repositorio.buscarPorIdentificador(id)).thenAnswer(chamada -> publicado);
		doAnswer(chamada -> { publicado = chamada.getArgument(0); return null; })
				.when(repositorio).alterar(any());
		servico.alterar(new Aviso(Optional.of(id), "Título atualizado", "Texto atualizado",
				agora.toLocalDate().plusDays(7), true, agora));
	}

	@Então("o conteúdo é atualizado preservando a data de publicação")
	public void verificarEdicao() {
		assertEquals("Título atualizado", publicado.getTitulo());
		assertEquals("Texto atualizado", publicado.getTexto());
		assertEquals(agora.toLocalDate().plusDays(7), publicado.getValidade());
		assertEquals(agora, publicado.getPublicadoEm());
		verify(repositorio).alterar(publicado);
	}

	@Quando("um aluno tenta editar um aviso")
	public void editarComoAluno() {
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		when(seguranca.possuiAutorizacao(Autorizacao.ALUNO.name())).thenReturn(true);
		prepararAluno();
		capturar(() -> servico.alterar(new Aviso(Optional.of(new AvisoIdentificador("1")),
				"Título atualizado", "Texto atualizado", agora.toLocalDate(), true, agora)));
	}

	@Então("a edição sem autorização é recusada")
	public void verificarEdicaoRecusada() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
		verify(repositorio, never()).alterar(any());
	}

	private void prepararAluno() {
		when(seguranca.getUsuario()).thenReturn("aluno@aluno.cem.edu.br");
		when(usuarios.buscarPorEmail(any()))
				.thenReturn(
						new Usuario(
								Optional.of(new UsuarioIdentificador("1")),
								"Aluno",
								new UsuarioEmail("aluno@aluno.cem.edu.br"),
								new UsuarioSenha("Cem@2026!"),
								Autorizacao.ALUNO,
								null,
								null,
								UsuarioSituacao.ATIVO));
	}

	@Então("a publicação sem autorização é recusada")
	public void verificarAutorizacaoPublicacao() {
		assertInstanceOf(NaoAutorizadoExcecao.class, excecaoCapturada);
		verify(repositorio, never()).incluir(any());
	}

	@Quando("publico um aviso com validade de ontem")
	public void publicarValidadePassada() {
		capturar(() -> servico.publicar("Título", "Texto", agora.toLocalDate().minusDays(1)));
	}

	@Então("a validade passada é recusada")
	public void verificarValidadePassada() {
		assertInstanceOf(IllegalArgumentException.class, excecaoCapturada);
		verify(repositorio, never()).incluir(any());
	}

	@Quando("consulto um aviso no último dia e no dia seguinte")
	public void consultarValidade() {
		var aviso =
				new Aviso(Optional.empty(), "Título", "Texto", agora.toLocalDate(), true, agora);
		visivelNoUltimoDia = aviso.visivel(agora.toLocalDate());
		visivelDepois = aviso.visivel(agora.toLocalDate().plusDays(1));
	}

	@Então("o aviso só é exibido até o último dia de validade")
	public void verificarUltimoDia() {
		assertTrue(visivelNoUltimoDia);
		assertFalse(visivelDepois);
	}

	private AvisoIdentificador prepararExpirado() {
		var id = new AvisoIdentificador("1");
		publicado = new Aviso(Optional.of(id), "Feriado", "Texto", agora.toLocalDate().minusDays(1), true, agora.minusDays(7));
		when(repositorio.existePorIdentificador(id)).thenReturn(true);
		when(repositorio.buscarPorIdentificador(id)).thenAnswer(chamada -> publicado);
		return id;
	}

	@Quando("tento alternar um aviso expirado sem renovar a validade")
	public void alternarExpirado() {
		var id = prepararExpirado();
		capturar(() -> servico.alternar(id));
	}

	@Então("a reativação é recusada sem alterar o aviso")
	public void verificarExpiradoRecusado() {
		assertInstanceOf(IllegalStateException.class, excecaoCapturada);
		verify(repositorio, never()).alterar(any());
	}

	@Quando("reativo um aviso expirado informando nova validade")
	public void reativarExpirado() {
		var id = prepararExpirado();
		doAnswer(chamada -> { publicado = chamada.getArgument(0); return null; })
				.when(repositorio).alterar(any());
		servico.alterar(new Aviso(Optional.of(id), publicado.getTitulo(), publicado.getTexto(),
				agora.toLocalDate().plusDays(7), true, publicado.getPublicadoEm()));
	}

	@Então("o aviso volta a ser visível preservando a publicação")
	public void verificarReativacao() {
		assertTrue(publicado.visivel(agora.toLocalDate()));
		assertEquals(agora.minusDays(7), publicado.getPublicadoEm());
	}

	private void capturar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}
}
