package br.com.cem.dominio.comunicacao.notificacao;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.usuario.Usuario;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioSenha;
import br.com.cem.dominio.acesso.usuario.UsuarioSituacao;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.comunicacao.notificacao.spi.IDestinatariosNotificacaoServico;
import br.com.cem.dominio.comunicacao.notificacao.spi.IMonitorNotificacaoServico;
import br.com.cem.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.cem.dominio.spi.IEnviadorEmailServico;
import br.com.cem.dominio.spi.IRelogioServico;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class NotificacaoStepDefinitions {
	private static int proximoId = 1;

	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final INotificacaoRepositorio repositorio = mock(INotificacaoRepositorio.class);
	private final IRelogioServico relogio = mock(IRelogioServico.class);
	private final IUsuarioRepositorio usuarios = mock(IUsuarioRepositorio.class);
	private final IDestinatariosNotificacaoServico destinatarios = mock(IDestinatariosNotificacaoServico.class);
	private final IMonitorNotificacaoServico monitores = mock(IMonitorNotificacaoServico.class);
	private final IEnviadorEmailServico enviadorEmailServico = mock(IEnviadorEmailServico.class);
	private final NotificacaoServico servico =
			new NotificacaoServico(seguranca, repositorio, relogio, usuarios, destinatarios, monitores,
					enviadorEmailServico);

	private static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 5, 9, 0);
	private static final String DOMINIO_PADRAO = "cem.edu.br";
	private final Map<String, UsuarioIdentificador> destinatarioPorDominio = new HashMap<>();

	private final List<Notificacao> criadas = new ArrayList<>();
	private final List<Notificacao> notificacoesAlteradas = new ArrayList<>();
	private RuntimeException excecaoCapturada;

	private String sessaoReferencia;
	private String disciplina;
	private UsuarioIdentificador monitorAtual;
	private List<UsuarioIdentificador> alunosAtuais;
	private LocalDateTime inicioAtual;
	private boolean canceladaAtual;
	private String emailDoDestinatario;
	private String disciplinaDoProfessor;
	private List<UsuarioIdentificador> alunosDaDisciplina;

	private Notificacao notificacaoDoUsuario;
	private Notificacao notificacaoDoOutroUsuario;
	private Collection<Notificacao> historico;

	public NotificacaoStepDefinitions() {
		when(relogio.agora()).thenReturn(AGORA);
		when(repositorio.incluir(any())).thenAnswer(chamada -> {
			Notificacao notificacao = chamada.getArgument(0);
			criadas.add(notificacao);
			return notificacao;
		});
		when(usuarios.buscarPorIdentificador(any()))
				.thenReturn(usuarioComEmail(new UsuarioIdentificador("0"), "generico@cem.edu.br", Autorizacao.ALUNO));
	}

	@Dado("que existe um usuário ativo com o perfil {string}")
	public void que_existe_um_usuario_ativo_com_o_perfil(String papel) {
		definirUsuariosAtivos(papel, List.of(DOMINIO_PADRAO));
	}

	@Dado("que existem usuários ativos do perfil {string} nos domínios {string} e {string}")
	public void que_existem_usuarios_ativos_em_dois_dominios(String papel, String dominio1, String dominio2) {
		definirUsuariosAtivos(papel, List.of(dominio1, dominio2));
	}

	private void definirUsuariosAtivos(String papel, List<String> dominios) {
		var lista = new ArrayList<UsuarioIdentificador>();
		for (var dominio : dominios) {
			var destinatario = new UsuarioIdentificador(String.valueOf(proximoId++));
			when(usuarios.buscarPorIdentificador(destinatario))
					.thenReturn(usuarioComEmail(destinatario, "pessoa" + destinatario + "@" + dominio,
							Autorizacao.valueOf(papel)));
			lista.add(destinatario);
			destinatarioPorDominio.put(dominio, destinatario);
		}
		when(destinatarios.listarAtivosPorPapel(Autorizacao.valueOf(papel))).thenReturn(lista);
	}

	@Quando("um usuário com o perfil {string} envia uma notificação manual para o perfil {string} com o título {string} e o texto {string}")
	public void enviar_para_um_perfil(String perfilRemetente, String perfilAlvo, String titulo, String texto) {
		autorizarComo(perfilRemetente);
		servico.enviarManual(List.of(Autorizacao.valueOf(perfilAlvo)), titulo, texto);
	}

	@Então("uma notificação é criada para cada usuário ativo do perfil {string}")
	public void verificar_criada_para_perfil(String papel) {
		var destinatariosDoPapel = destinatarios.listarAtivosPorPapel(Autorizacao.valueOf(papel));
		assertEquals(destinatariosDoPapel.size(), criadas.size());
		for (var notificacao : criadas) {
			assertEquals(TipoNotificacao.MANUAL, notificacao.getTipo());
			assertTrue(destinatariosDoPapel.contains(notificacao.getDestinatario()));
		}
	}

	@Quando("um usuário com o perfil {string} tenta enviar uma notificação manual")
	public void tentar_enviar_sem_permissao(String perfilRemetente) {
		autorizarComo(perfilRemetente);
		capturar(() -> servico.enviarManual(List.of(Autorizacao.ALUNO), "Título", "Texto"));
	}

	@Quando("um aluno com status de monitor envia uma notificação manual para o perfil {string} com o título {string} e o texto {string}")
	public void enviar_como_monitor(String perfilAlvo, String titulo, String texto) {
		autorizarComoMonitor(DOMINIO_PADRAO);
		servico.enviarManual(List.of(Autorizacao.valueOf(perfilAlvo)), titulo, texto);
	}

	@Então("uma notificação é criada para cada usuário ativo do perfil {string} do mesmo domínio do remetente")
	public void verificar_criada_mesmo_dominio_do_remetente(String papel) {
		verificar_criada_para_perfil(papel);
	}

	@Quando("um usuário com o perfil {string} do domínio {string} envia uma notificação manual para o perfil {string} com o título {string} e o texto {string}")
	public void enviar_de_um_dominio(String perfilRemetente, String dominioRemetente, String perfilAlvo, String titulo,
			String texto) {
		autorizarComoNoDominio(perfilRemetente, dominioRemetente);
		servico.enviarManual(List.of(Autorizacao.valueOf(perfilAlvo)), titulo, texto);
	}

	@Quando("um aluno com status de monitor do domínio {string} envia uma notificação manual para o perfil {string} com o título {string} e o texto {string}")
	public void enviar_como_monitor_de_um_dominio(String dominioRemetente, String perfilAlvo, String titulo,
			String texto) {
		autorizarComoMonitor(dominioRemetente);
		servico.enviarManual(List.of(Autorizacao.valueOf(perfilAlvo)), titulo, texto);
	}

	@Então("só o usuário do domínio {string} recebe a notificação")
	public void verificar_so_dominio_recebe(String dominio) {
		assertEquals(1, criadas.size());
		assertEquals(destinatarioPorDominio.get(dominio), criadas.get(0).getDestinatario());
	}

	@Então("os usuários dos dois domínios recebem a notificação")
	public void verificar_dois_dominios_recebem() {
		assertEquals(destinatarioPorDominio.size(), criadas.size());
		var recebidos = new ArrayList<UsuarioIdentificador>();
		for (var notificacao : criadas) {
			recebidos.add(notificacao.getDestinatario());
		}
		for (var destinatario : destinatarioPorDominio.values()) {
			assertTrue(recebidos.contains(destinatario));
		}
	}

	@Quando("um usuário com o perfil {string} envia uma notificação manual para os perfis {string} e {string} com o título {string} e o texto {string}")
	public void enviar_para_dois_perfis(String perfilRemetente, String perfilAlvo1, String perfilAlvo2, String titulo,
			String texto) {
		autorizarComo(perfilRemetente);
		servico.enviarManual(List.of(Autorizacao.valueOf(perfilAlvo1), Autorizacao.valueOf(perfilAlvo2)), titulo,
				texto);
	}

	@Então("uma notificação é criada para cada usuário ativo dos perfis {string} e {string}")
	public void verificar_criada_para_dois_perfis(String papel1, String papel2) {
		var esperados = new ArrayList<>(destinatarios.listarAtivosPorPapel(Autorizacao.valueOf(papel1)));
		esperados.addAll(destinatarios.listarAtivosPorPapel(Autorizacao.valueOf(papel2)));
		assertEquals(esperados.size(), criadas.size());
	}

	@Dado("que uma sessão foi agendada com um monitor e dois alunos participantes")
	public void preparar_sessao_agendada() {
		prepararSessaoPadrao();
	}

	@Dado("que uma sessão existente tem um monitor e dois alunos participantes")
	public void preparar_sessao_existente() {
		prepararSessaoPadrao();
	}

	private void prepararSessaoPadrao() {
		sessaoReferencia = "1";
		disciplina = "Cálculo I";
		monitorAtual = new UsuarioIdentificador("10");
		alunosAtuais = List.of(new UsuarioIdentificador("11"), new UsuarioIdentificador("12"));
	}

	@Quando("a notificação automática de agendamento é gerada para essa sessão")
	public void gerar_notificacao_agendamento() {
		servico.notificarAgendamento(sessaoReferencia, disciplina, monitorAtual, alunosAtuais);
	}

	@Então("o monitor e os dois alunos recebem uma notificação do tipo agendamento")
	public void verificar_notificacao_agendamento() {
		verificarNotificacaoDeSessao(TipoNotificacao.AGENDAMENTO);
	}

	@Quando("a notificação automática de alteração é gerada para essa sessão")
	public void gerar_notificacao_alteracao() {
		servico.notificarAlteracao(sessaoReferencia, disciplina, monitorAtual, alunosAtuais);
	}

	@Então("o monitor e os dois alunos recebem uma notificação do tipo alteração")
	public void verificar_notificacao_alteracao() {
		verificarNotificacaoDeSessao(TipoNotificacao.ALTERACAO);
	}

	@Quando("a notificação automática de cancelamento é gerada para essa sessão")
	public void gerar_notificacao_cancelamento() {
		servico.notificarCancelamento(sessaoReferencia, disciplina, monitorAtual, alunosAtuais);
	}

	@Então("o monitor e os dois alunos recebem uma notificação do tipo cancelamento")
	public void verificar_notificacao_cancelamento() {
		verificarNotificacaoDeSessao(TipoNotificacao.CANCELAMENTO);
	}

	private void verificarNotificacaoDeSessao(TipoNotificacao tipo) {
		assertEquals(3, criadas.size());
		var destinatariosRecebidos = new ArrayList<UsuarioIdentificador>();
		for (var notificacao : criadas) {
			assertEquals(tipo, notificacao.getTipo());
			assertEquals(Optional.of(sessaoReferencia), notificacao.getSessaoReferencia());
			destinatariosRecebidos.add(notificacao.getDestinatario());
		}
		assertTrue(destinatariosRecebidos.contains(monitorAtual));
		for (var aluno : alunosAtuais) {
			assertTrue(destinatariosRecebidos.contains(aluno));
		}
	}

	@Dado("que uma sessão agendada, não cancelada, começa em {int} hora(s)")
	public void preparar_sessao_a_comecar(Integer horas) {
		prepararSessaoPadrao();
		inicioAtual = AGORA.plusHours(horas);
		canceladaAtual = false;
		if (horas <= 1) {
			// O lembrete de 24h já teria sido enviado antes de chegar tão perto do início.
			when(repositorio.existeParaSessao(sessaoReferencia, TipoNotificacao.LEMBRETE_24H)).thenReturn(true);
		}
	}

	@Dado("que uma sessão cancelada começaria em {int} horas")
	public void preparar_sessao_cancelada(Integer horas) {
		prepararSessaoPadrao();
		inicioAtual = AGORA.plusHours(horas);
		canceladaAtual = true;
	}

	@Dado("que o lembrete de {int} horas de uma sessão já foi enviado")
	public void preparar_lembrete_ja_enviado(Integer horas) {
		prepararSessaoPadrao();
		inicioAtual = AGORA.plusHours(horas);
		canceladaAtual = false;
		when(repositorio.existeParaSessao(sessaoReferencia, TipoNotificacao.LEMBRETE_24H)).thenReturn(true);
	}

	@Quando("a verificação de lembretes é executada")
	public void executar_verificacao_lembretes() {
		servico.verificarLembrete(sessaoReferencia, disciplina, monitorAtual, alunosAtuais, inicioAtual,
				canceladaAtual);
	}

	@Quando("a verificação de lembretes é executada novamente para essa sessão")
	public void executar_verificacao_lembretes_novamente() {
		executar_verificacao_lembretes();
	}

	@Então("o monitor e os alunos participantes recebem um lembrete de {int} hora(s)")
	public void verificar_lembrete_enviado(Integer horas) {
		var tipo = horas == 24 ? TipoNotificacao.LEMBRETE_24H : TipoNotificacao.LEMBRETE_1H;
		verificarNotificacaoDeSessao(tipo);
	}

	@Então("nenhum lembrete de {int} horas é enviado de novo para essa sessão")
	public void verificar_lembrete_nao_duplicado(Integer horas) {
		assertTrue(criadas.isEmpty());
	}

	@Então("nenhum lembrete é enviado para essa sessão")
	public void verificar_nenhum_lembrete() {
		assertTrue(criadas.isEmpty());
	}

	@Dado("que um usuário tem uma notificação não lida")
	public void preparar_notificacao_nao_lida() {
		var destinatario = new UsuarioIdentificador("20");
		var id = new NotificacaoIdentificador("100");
		notificacaoDoUsuario = new Notificacao(Optional.of(id), destinatario, TipoNotificacao.MANUAL, "Título",
				"Texto", Optional.empty(), false, AGORA);
		when(repositorio.existePorIdentificador(id)).thenReturn(true);
		when(repositorio.buscarPorIdentificador(id)).thenAnswer(chamada -> notificacaoDoUsuario);
		doAnswer(chamada -> {
			notificacaoDoUsuario = chamada.getArgument(0);
			return null;
		}).when(repositorio).alterar(any());
		autenticarComo(destinatario, "destinatario@cem.edu.br");
	}

	@Quando("o destinatário marca essa notificação como lida")
	public void marcar_como_lida() {
		servico.marcarComoLida(new NotificacaoIdentificador("100"));
	}

	@Então("a notificação passa a constar como lida para esse destinatário")
	public void verificar_lida() {
		assertTrue(notificacaoDoUsuario.getLida());
	}

	@Dado("que dois usuários receberam a mesma notificação automática")
	public void preparar_notificacoes_de_dois_usuarios() {
		var destinatario1 = new UsuarioIdentificador("21");
		var destinatario2 = new UsuarioIdentificador("22");
		var id1 = new NotificacaoIdentificador("101");
		var id2 = new NotificacaoIdentificador("102");
		notificacaoDoUsuario = new Notificacao(Optional.of(id1), destinatario1, TipoNotificacao.AGENDAMENTO,
				"Título", "Texto", Optional.of("1"), false, AGORA);
		notificacaoDoOutroUsuario = new Notificacao(Optional.of(id2), destinatario2, TipoNotificacao.AGENDAMENTO,
				"Título", "Texto", Optional.of("1"), false, AGORA);
		when(repositorio.existePorIdentificador(id1)).thenReturn(true);
		when(repositorio.buscarPorIdentificador(id1)).thenAnswer(chamada -> notificacaoDoUsuario);
		doAnswer(chamada -> {
			notificacaoDoUsuario = chamada.getArgument(0);
			return null;
		}).when(repositorio).alterar(any());
		autenticarComo(destinatario1, "primeiro@cem.edu.br");
	}

	@Quando("um dos destinatários marca a própria notificação como lida")
	public void marcar_proprio_como_lida() {
		servico.marcarComoLida(new NotificacaoIdentificador("101"));
	}

	@Então("a notificação do outro destinatário continua não lida")
	public void verificar_outro_continua_nao_lida() {
		assertTrue(notificacaoDoUsuario.getLida());
		assertFalse(notificacaoDoOutroUsuario.getLida());
	}

	@Quando("outro usuário tenta marcar essa notificação como lida")
	public void outro_tenta_marcar_como_lida() {
		autenticarComo(new UsuarioIdentificador("99"), "outro@cem.edu.br");
		capturar(() -> servico.marcarComoLida(new NotificacaoIdentificador("100")));
	}

	@Então("a operação é recusada")
	public void verificar_operacao_recusada() {
		assertNotNull(excecaoCapturada);
	}

	@Dado("que um usuário tem notificações lidas e não lidas")
	public void preparar_historico_misto() {
		var destinatario = new UsuarioIdentificador("30");
		var naoLida = new Notificacao(Optional.of(new NotificacaoIdentificador("200")), destinatario,
				TipoNotificacao.MANUAL, "Não lida", "Texto", Optional.empty(), false, AGORA);
		when(repositorio.listarPorDestinatario(destinatario, true)).thenReturn(List.of(naoLida));
		autenticarComo(destinatario, "historico@cem.edu.br");
	}

	@Quando("o usuário consulta o próprio histórico filtrando por não lidas")
	public void consultar_historico_nao_lidas() {
		historico = servico.listarHistorico(true);
	}

	@Então("só as notificações não lidas desse usuário aparecem no resultado")
	public void verificar_historico_nao_lidas() {
		assertEquals(1, historico.size());
		for (var notificacao : historico) {
			assertFalse(notificacao.getLida());
		}
	}

	@Quando("o usuário marca todas as próprias notificações como lidas")
	public void marcar_todas_como_lidas() {
		doAnswer(chamada -> {
			notificacoesAlteradas.add(chamada.getArgument(0));
			return null;
		}).when(repositorio).alterar(any());
		servico.marcarTodasComoLidas();
	}

	@Então("todas as notificações desse usuário passam a constar como lidas")
	public void verificar_todas_lidas() {
		assertFalse(notificacoesAlteradas.isEmpty());
		for (var notificacao : notificacoesAlteradas) {
			assertTrue(notificacao.getLida());
		}
	}

	@Dado("que existe um usuário ativo com o perfil {string} com preferência de receber por e-mail")
	public void que_existe_usuario_ativo_com_preferencia_email(String papel) {
		var destinatario = new UsuarioIdentificador(String.valueOf(proximoId++));
		emailDoDestinatario = "pessoa" + destinatario + "@" + DOMINIO_PADRAO;
		var usuario = new Usuario(Optional.of(destinatario), "Usuário de teste", new UsuarioEmail(emailDoDestinatario),
				new UsuarioSenha("Cem@2026!"), Autorizacao.valueOf(papel), null, null, UsuarioSituacao.ATIVO, true);
		when(usuarios.buscarPorIdentificador(destinatario)).thenReturn(usuario);
		when(destinatarios.listarAtivosPorPapel(Autorizacao.valueOf(papel))).thenReturn(List.of(destinatario));
	}

	@Então("o destinatário também recebe um e-mail com o título e o texto da notificação")
	public void verificar_recebeu_email() {
		verify(enviadorEmailServico).enviar(emailDoDestinatario, "Aviso importante", "Leia com atenção");
	}

	@Então("nenhum e-mail é enviado")
	public void verificar_nenhum_email_enviado() {
		verifyNoInteractions(enviadorEmailServico);
	}

	@Dado("que um professor tem uma disciplina com alunos nas sessões")
	public void preparar_professor_com_disciplina() {
		var professor = new UsuarioIdentificador(String.valueOf(proximoId++));
		disciplinaDoProfessor = "Cálculo I";
		alunosDaDisciplina = List.of(new UsuarioIdentificador(String.valueOf(proximoId++)),
				new UsuarioIdentificador(String.valueOf(proximoId++)));
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		when(seguranca.possuiAutorizacao(Autorizacao.PROFESSOR.name())).thenReturn(true);
		autenticarComo(professor, "professor" + professor + "@" + DOMINIO_PADRAO, Autorizacao.PROFESSOR);
		when(destinatarios.listarGruposDeDisciplina(professor))
				.thenReturn(List.of(new GrupoDisciplina(disciplinaDoProfessor, alunosDaDisciplina)));
	}

	@Quando("o professor envia uma notificação manual por disciplina com o título {string} e o texto {string}")
	public void enviar_manual_por_disciplina(String titulo, String texto) {
		servico.enviarManualPorDisciplina(disciplinaDoProfessor, titulo, texto);
	}

	@Então("todos os alunos da disciplina recebem a notificação")
	public void verificar_alunos_disciplina_recebem() {
		assertEquals(alunosDaDisciplina.size(), criadas.size());
		for (var notificacao : criadas) {
			assertTrue(alunosDaDisciplina.contains(notificacao.getDestinatario()));
		}
	}

	@Quando("o professor tenta enviar uma notificação manual por disciplina para uma disciplina que não é sua")
	public void tentar_enviar_disciplina_errada() {
		capturar(() -> servico.enviarManualPorDisciplina("Disciplina Inexistente", "Título", "Texto"));
	}

	private void autorizarComo(String papel) {
		autorizarComoNoDominio(papel, DOMINIO_PADRAO);
	}

	private void autorizarComoNoDominio(String papel, String dominio) {
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		when(seguranca.possuiAutorizacao(papel)).thenReturn(true);
		var remetente = new UsuarioIdentificador(String.valueOf(proximoId++));
		autenticarComo(remetente, "remetente" + remetente + "@" + dominio, Autorizacao.valueOf(papel));
	}

	private void autorizarComoMonitor(String dominio) {
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		when(seguranca.possuiAutorizacao(Autorizacao.ALUNO.name())).thenReturn(true);
		var remetente = new UsuarioIdentificador(String.valueOf(proximoId++));
		autenticarComo(remetente, "monitor" + remetente + "@" + dominio, Autorizacao.ALUNO);
		when(monitores.eMonitor(remetente)).thenReturn(true);
	}

	private void autenticarComo(UsuarioIdentificador identificador, String email) {
		autenticarComo(identificador, email, Autorizacao.PROFESSOR);
	}

	private void autenticarComo(UsuarioIdentificador identificador, String email, Autorizacao papel) {
		when(seguranca.getUsuario()).thenReturn(email);
		var usuario = usuarioComEmail(identificador, email, papel);
		when(usuarios.buscarPorEmail(any())).thenReturn(usuario);
		when(usuarios.buscarPorIdentificador(identificador)).thenReturn(usuario);
	}

	private Usuario usuarioComEmail(UsuarioIdentificador identificador, String email, Autorizacao papel) {
		return new Usuario(Optional.of(identificador), "Usuário de teste", new UsuarioEmail(email),
				new UsuarioSenha("Cem@2026!"), papel, null, null, UsuarioSituacao.ATIVO);
	}

	private void capturar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}
}
