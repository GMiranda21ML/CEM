package br.com.cem.dominio.comunicacao.notificacao;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.comunicacao.notificacao.spi.IDestinatariosNotificacaoServico;
import br.com.cem.dominio.comunicacao.notificacao.spi.IMonitorNotificacaoServico;
import br.com.cem.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.cem.dominio.comunicacao.notificacao.spi.INotificacaoSessaoServico;
import br.com.cem.dominio.spi.IEnviadorEmailServico;
import br.com.cem.dominio.spi.IRelogioServico;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutenticadoExcecao;

public final class NotificacaoServico
		extends AgregadoServicoAbstrato<NotificacaoIdentificador, Notificacao, NotificacaoAutorizacoes>
		implements INotificacaoSessaoServico {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe notificação com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe uma notificação com o identificador %s";

	private static final long LEMBRETE_24H_MINUTOS = 24 * 60;
	private static final long LEMBRETE_1H_MINUTOS = 60;

	private final INotificacaoRepositorio repositorio;
	private final IRelogioServico relogio;
	private final IUsuarioRepositorio usuarios;
	private final IDestinatariosNotificacaoServico destinatarios;
	private final IMonitorNotificacaoServico monitores;
	private final IEnviadorEmailServico enviadorEmailServico;

	public NotificacaoServico(ISegurancaServico segurancaServico, INotificacaoRepositorio repositorio,
			IRelogioServico relogio, IUsuarioRepositorio usuarios, IDestinatariosNotificacaoServico destinatarios,
			IMonitorNotificacaoServico monitores, IEnviadorEmailServico enviadorEmailServico) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.relogio = Objects.requireNonNull(relogio);
		this.usuarios = Objects.requireNonNull(usuarios);
		this.destinatarios = Objects.requireNonNull(destinatarios);
		this.monitores = Objects.requireNonNull(monitores);
		this.enviadorEmailServico = Objects.requireNonNull(enviadorEmailServico);
	}

	@Override
	public NotificacaoAutorizacoes criarAutorizacoes(Optional<NotificacaoIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var ehProfessorOuMonitor = possuiPapel(Autorizacao.PROFESSOR) || ehMonitor();
		var enviarManual = possuiPapel(Autorizacao.ADMINISTRADOR) || possuiPapel(Autorizacao.COORDENADOR)
				|| ehProfessorOuMonitor;

		var destinatarioDaNotificacao = identificador.isPresent() && repositorio.existePorIdentificador(identificador.get())
				&& ehDestinatario(repositorio.buscarPorIdentificador(identificador.get()));

		return new NotificacaoAutorizacoes(false, estaAutenticado(), false, false, enviarManual, ehProfessorOuMonitor,
				destinatarioDaNotificacao);
	}

	private boolean ehMonitor() {
		if (!possuiPapel(Autorizacao.ALUNO)) {
			return false;
		}
		return monitores.eMonitor(usuarioAtual());
	}

	private UsuarioIdentificador usuarioAtual() {
		return usuarios.buscarPorEmail(new UsuarioEmail(getSegurancaServico().getUsuario())).getIdentificador()
				.orElseThrow();
	}

	private boolean possuiPapel(Autorizacao papel) {
		try {
			return getSegurancaServico().possuiAutorizacao(papel.name());
		} catch (NaoAutenticadoExcecao excecao) {
			return false;
		}
	}

	private boolean estaAutenticado() {
		try {
			getSegurancaServico().getUsuario();
			return true;
		} catch (NaoAutenticadoExcecao excecao) {
			return false;
		}
	}

	private boolean ehDestinatario(Notificacao notificacao) {
		if (!estaAutenticado()) {
			return false;
		}
		var usuario = usuarios.buscarPorIdentificador(notificacao.getDestinatario());
		return usuario.getEmailInstitucional().toString().equalsIgnoreCase(getSegurancaServico().getUsuario());
	}

	/**
	 * Envia uma notificação manual para todos os usuários ativos dos perfis escolhidos
	 * (RN001/RN002). Coordenador, professor e monitor só alcançam o próprio domínio de e-mail;
	 * o administrador não tem essa restrição (RN002a).
	 */
	public void enviarManual(Collection<Autorizacao> papeisAlvo, String titulo, String texto) {
		Objects.requireNonNull(papeisAlvo);
		Objects.requireNonNull(titulo);
		Objects.requireNonNull(texto);

		validarAutorizacao(Optional.empty(), NotificacaoAutorizacoes::getEnviarManual);
		Validate.notEmpty(papeisAlvo, "Escolha ao menos um perfil destinatário");

		var remetente = usuarioAtual();
		var dominioRemetente = possuiPapel(Autorizacao.ADMINISTRADOR) ? Optional.<String>empty()
				: Optional.of(usuarios.buscarPorIdentificador(remetente).getEmailInstitucional().getDominio());

		for (var papel : papeisAlvo) {
			var usuariosDoPapel = destinatarios.listarAtivosPorPapel(papel);
			for (var destinatario : usuariosDoPapel) {
				if (dominioRemetente.isPresent() && !mesmoDominio(destinatario, dominioRemetente.get())) {
					continue;
				}
				incluirNotificacao(destinatario, TipoNotificacao.MANUAL, titulo, texto, Optional.empty(),
						Optional.of(remetente));
			}
		}
	}

	/**
	 * Lista os grupos de disciplina do próprio remetente (professor ou monitor), com os alunos
	 * de cada um, para escolher o destino de um envio manual por disciplina.
	 */
	public Collection<GrupoDisciplina> listarGruposDeDisciplina() {
		validarAutorizacao(Optional.empty(), NotificacaoAutorizacoes::getEnviarManualPorDisciplina);
		return destinatarios.listarGruposDeDisciplina(usuarioAtual());
	}

	/**
	 * Envia uma notificação manual para os alunos das sessões de uma disciplina do próprio
	 * remetente (professor ou monitor), em vez de por perfil.
	 */
	public void enviarManualPorDisciplina(String disciplina, String titulo, String texto) {
		Objects.requireNonNull(disciplina);
		Objects.requireNonNull(titulo);
		Objects.requireNonNull(texto);

		validarAutorizacao(Optional.empty(), NotificacaoAutorizacoes::getEnviarManualPorDisciplina);

		var remetente = usuarioAtual();
		GrupoDisciplina grupo = null;
		for (var candidato : destinatarios.listarGruposDeDisciplina(remetente)) {
			if (candidato.getDisciplina().equals(disciplina)) {
				grupo = candidato;
				break;
			}
		}
		Validate.notNull(grupo, "Disciplina fora dos grupos do remetente: %s", disciplina);

		for (var aluno : grupo.getAlunos()) {
			incluirNotificacao(aluno, TipoNotificacao.MANUAL, titulo, texto, Optional.empty(), Optional.of(remetente));
		}
	}

	private boolean mesmoDominio(UsuarioIdentificador destinatario, String dominio) {
		return usuarios.buscarPorIdentificador(destinatario).getEmailInstitucional().getDominio().equals(dominio);
	}

	/**
	 * Inclui a notificação e, se o destinatário também preferir receber por e-mail, envia o
	 * e-mail correspondente (RN "Também receber por e-mail").
	 */
	private void incluirNotificacao(UsuarioIdentificador destinatario, TipoNotificacao tipo, String titulo,
			String texto, Optional<String> sessaoReferencia, Optional<UsuarioIdentificador> remetente) {
		repositorio.incluir(new Notificacao(Optional.empty(), destinatario, tipo, titulo, texto, sessaoReferencia,
				false, relogio.agora(), remetente));

		var usuario = usuarios.buscarPorIdentificador(destinatario);
		if (usuario.getReceberNotificacaoPorEmail()) {
			enviadorEmailServico.enviar(usuario.getEmailInstitucional().toString(), titulo, texto);
		}
	}

	/** Lista o histórico de notificações do próprio usuário autenticado (RN006). */
	public Collection<Notificacao> listarHistorico(boolean apenasNaoLidas) {
		return repositorio.listarPorDestinatario(usuarioAtual(), apenasNaoLidas);
	}

	/** Marca todas as notificações não lidas do próprio usuário autenticado como lidas. */
	public void marcarTodasComoLidas() {
		validarAutorizacao(Optional.empty(), NotificacaoAutorizacoes::getBuscar);
		for (var notificacao : repositorio.listarPorDestinatario(usuarioAtual(), true)) {
			repositorio.alterar(notificacao.marcarComoLida());
		}
	}

	/** Marca uma notificação como lida; só o próprio destinatário pode fazer isso (RN005). */
	public void marcarComoLida(NotificacaoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		validarAutorizacao(Optional.of(identificador), NotificacaoAutorizacoes::getMarcarComoLida);
		validarExistencia(identificador);

		repositorio.alterar(repositorio.buscarPorIdentificador(identificador).marcarComoLida());
	}

	@Override
	public void notificarAgendamento(String sessaoReferencia, String disciplina, UsuarioIdentificador monitor,
			Collection<UsuarioIdentificador> alunos) {
		var texto = "A sessão de " + disciplina + " foi agendada.";
		notificarParticipantes(sessaoReferencia, TipoNotificacao.AGENDAMENTO, "Sessão agendada", texto, monitor,
				alunos);
	}

	@Override
	public void notificarAlteracao(String sessaoReferencia, String disciplina, UsuarioIdentificador monitor,
			Collection<UsuarioIdentificador> alunos) {
		var texto = "A sessão de " + disciplina + " foi remarcada.";
		notificarParticipantes(sessaoReferencia, TipoNotificacao.ALTERACAO, "Sessão remarcada", texto, monitor,
				alunos);
	}

	@Override
	public void notificarCancelamento(String sessaoReferencia, String disciplina, UsuarioIdentificador monitor,
			Collection<UsuarioIdentificador> alunos) {
		var texto = "A sessão de " + disciplina + " foi cancelada.";
		notificarParticipantes(sessaoReferencia, TipoNotificacao.CANCELAMENTO, "Sessão cancelada", texto, monitor,
				alunos);
	}

	@Override
	public void notificarResposta(String sessaoReferencia, String disciplina, UsuarioIdentificador monitor, String texto) {
		incluirNotificacao(monitor, TipoNotificacao.RESPOSTA_SESSAO, "Resposta sobre sessão",
				"A resposta sobre a sessão de " + disciplina + ": " + texto, Optional.of(sessaoReferencia),
				Optional.empty());
	}

	@Override
	public void notificarInclusaoAluno(String sessaoReferencia, String disciplina, UsuarioIdentificador aluno) {
		incluirNotificacao(aluno, TipoNotificacao.AGENDAMENTO, "Convite para sessão",
				"Você foi incluído em uma sessão de " + disciplina + ".", Optional.of(sessaoReferencia),
				Optional.empty());
	}

	/**
	 * Gera os lembretes de 24h e 1h antes do início de uma sessão agendada, sem repetir o mesmo
	 * lembrete (RN004). Chamado periodicamente pela infraestrutura para cada sessão futura.
	 */
	public void verificarLembrete(String sessaoReferencia, String disciplina, UsuarioIdentificador monitor,
			Collection<UsuarioIdentificador> alunos, LocalDateTime inicio, boolean cancelada) {
		Objects.requireNonNull(sessaoReferencia);
		Objects.requireNonNull(inicio);

		if (cancelada) {
			return;
		}

		var restante = Duration.between(relogio.agora(), inicio);
		if (restante.isNegative()) {
			return;
		}

		if (restante.toMinutes() <= LEMBRETE_24H_MINUTOS
				&& !repositorio.existeParaSessao(sessaoReferencia, TipoNotificacao.LEMBRETE_24H)) {
			var texto = "A sessão de " + disciplina + " começa em 24 horas.";
			notificarParticipantes(sessaoReferencia, TipoNotificacao.LEMBRETE_24H, "Lembrete de sessão", texto,
					monitor, alunos);
		}

		if (restante.toMinutes() <= LEMBRETE_1H_MINUTOS
				&& !repositorio.existeParaSessao(sessaoReferencia, TipoNotificacao.LEMBRETE_1H)) {
			var texto = "A sessão de " + disciplina + " começa em 1 hora.";
			notificarParticipantes(sessaoReferencia, TipoNotificacao.LEMBRETE_1H, "Lembrete de sessão", texto,
					monitor, alunos);
		}
	}

	private void notificarParticipantes(String sessaoReferencia, TipoNotificacao tipo, String titulo, String texto,
			UsuarioIdentificador monitor, Collection<UsuarioIdentificador> alunos) {
		List<UsuarioIdentificador> destinatariosDaSessao = new ArrayList<>();
		destinatariosDaSessao.add(monitor);
		for (var aluno : alunos) {
			destinatariosDaSessao.add(aluno);
		}

		for (var destinatario : destinatariosDaSessao) {
			incluirNotificacao(destinatario, tipo, titulo, texto, Optional.of(sessaoReferencia), Optional.empty());
		}
	}
}
