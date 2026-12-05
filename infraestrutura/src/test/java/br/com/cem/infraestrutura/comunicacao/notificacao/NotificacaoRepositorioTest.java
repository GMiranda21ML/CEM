package br.com.cem.infraestrutura.comunicacao.notificacao;

import static org.junit.jupiter.api.Assertions.*;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.usuario.Usuario;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioSenha;
import br.com.cem.dominio.acesso.usuario.UsuarioSituacao;
import br.com.cem.dominio.comunicacao.notificacao.Notificacao;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.TipoNotificacao;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.UsuarioRepositorio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.Optional;

@DataJpaTest
class NotificacaoRepositorioTest {
	private final LocalDateTime agora = LocalDateTime.of(2026, 12, 5, 9, 0);

	@Autowired private INotificacaoRepositorioJpa jpa;
	@Autowired private IUsuarioRepositorioJpa usuariosJpa;

	private UsuarioIdentificador destinatario;

	@BeforeEach
	void configurar() {
		var usuarios = new UsuarioRepositorio(usuariosJpa);
		destinatario = usuarios.incluir(new Usuario(Optional.empty(), "Aluno",
				new UsuarioEmail("aluno@aluno.cem.edu.br"), new UsuarioSenha("Cem@2026!"), Autorizacao.ALUNO, null,
				null, UsuarioSituacao.ATIVO)).getIdentificador().orElseThrow();
	}

	private NotificacaoRepositorio repositorio() {
		return new NotificacaoRepositorio(jpa, usuariosJpa);
	}

	@Test
	void persisteEBusca() {
		var repo = repositorio();
		var notificacao = repo.incluir(new Notificacao(Optional.empty(), destinatario, TipoNotificacao.MANUAL,
				"Aviso", "Texto", Optional.empty(), false, agora));
		var id = notificacao.getIdentificador().orElseThrow();

		assertTrue(repo.existePorIdentificador(id));
		assertEquals("Aviso", repo.buscarPorIdentificador(id).getTitulo());
		assertFalse(repo.existePorIdentificador(new NotificacaoIdentificador("999999")));
	}

	@Test
	void alterarMarcaComoLida() {
		var repo = repositorio();
		var notificacao = repo.incluir(new Notificacao(Optional.empty(), destinatario, TipoNotificacao.MANUAL,
				"Aviso", "Texto", Optional.empty(), false, agora));
		repo.alterar(notificacao.marcarComoLida());

		var persistida = repo.buscarPorIdentificador(notificacao.getIdentificador().orElseThrow());
		assertTrue(persistida.getLida());
	}

	@Test
	void existeParaSessaoDetectaDuplicidade() {
		var repo = repositorio();
		assertFalse(repo.existeParaSessao("1", TipoNotificacao.LEMBRETE_24H));

		repo.incluir(new Notificacao(Optional.empty(), destinatario, TipoNotificacao.LEMBRETE_24H, "Lembrete",
				"Texto", Optional.of("1"), false, agora));

		assertTrue(repo.existeParaSessao("1", TipoNotificacao.LEMBRETE_24H));
		assertFalse(repo.existeParaSessao("1", TipoNotificacao.LEMBRETE_1H));
		assertFalse(repo.existeParaSessao("2", TipoNotificacao.LEMBRETE_24H));
	}

	@Test
	void listarPorDestinatarioFiltraNaoLidas() {
		var repo = repositorio();
		var lida = repo.incluir(new Notificacao(Optional.empty(), destinatario, TipoNotificacao.MANUAL, "Lida",
				"Texto", Optional.empty(), false, agora));
		repo.alterar(lida.marcarComoLida());
		repo.incluir(new Notificacao(Optional.empty(), destinatario, TipoNotificacao.MANUAL, "Não lida", "Texto",
				Optional.empty(), false, agora));

		assertEquals(2, repo.listarPorDestinatario(destinatario, false).size());
		var naoLidas = repo.listarPorDestinatario(destinatario, true);
		assertEquals(1, naoLidas.size());
		assertEquals("Não lida", naoLidas.iterator().next().getTitulo());
	}
}
