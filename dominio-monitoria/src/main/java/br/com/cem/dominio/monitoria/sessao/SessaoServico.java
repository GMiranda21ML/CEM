package br.com.cem.dominio.monitoria.sessao;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.campus.spi.ICampusRepositorio;
import br.com.cem.dominio.acesso.curso.Curso;
import br.com.cem.dominio.acesso.curso.spi.ICursoRepositorio;
import br.com.cem.dominio.acesso.disciplina.spi.IDisciplinaRepositorio;
import br.com.cem.dominio.acesso.usuario.Usuario;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioSituacao;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.monitoria.candidatura.spi.ICandidaturaRepositorio;
import br.com.cem.dominio.monitoria.selecao.Selecao;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;
import br.com.cem.dominio.spi.IRelogioServico;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

import org.apache.commons.lang3.Validate;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class SessaoServico
		extends AgregadoServicoAbstrato<SessaoIdentificador, Sessao, SessaoAutorizacoes> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO =
			"Não existe sessão com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO =
			"Já existe sessão com o identificador %s";
	private final ISessaoRepositorio repositorio;
	private final IUsuarioRepositorio usuarioRepositorio;
	private final ICampusRepositorio campusRepositorio;
	private final IRelogioServico relogio;
	private final IDisciplinaRepositorio disciplinaRepositorio;
	private final ICursoRepositorio cursoRepositorio;
	private final ICandidaturaRepositorio candidaturaRepositorio;
	private final CopyOnWriteArrayList<ISessaoObservador> observadores = new CopyOnWriteArrayList<>();

	public SessaoServico(
			ISegurancaServico seguranca,
			ISessaoRepositorio repositorio,
			IUsuarioRepositorio usuarioRepositorio,
			ICampusRepositorio campusRepositorio,
			Collection<ISessaoObservador> observadores,
			IRelogioServico relogio,
			IDisciplinaRepositorio disciplinaRepositorio,
			ICursoRepositorio cursoRepositorio,
			ICandidaturaRepositorio candidaturaRepositorio) {
		super(
				seguranca,
				repositorio,
				IDENTIFICADOR_EXISTENTE_MODELO,
				IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.usuarioRepositorio = Objects.requireNonNull(usuarioRepositorio);
		this.campusRepositorio = Objects.requireNonNull(campusRepositorio);
		this.observadores.addAll(Objects.requireNonNull(observadores));
		this.relogio = Objects.requireNonNull(relogio);
		this.disciplinaRepositorio = Objects.requireNonNull(disciplinaRepositorio);
		this.cursoRepositorio = Objects.requireNonNull(cursoRepositorio);
		this.candidaturaRepositorio = Objects.requireNonNull(candidaturaRepositorio);
	}

	public void adicionarObservador(ISessaoObservador observador) {
		observadores.addIfAbsent(Objects.requireNonNull(observador));
	}

	public void removerObservador(ISessaoObservador observador) {
		observadores.remove(Objects.requireNonNull(observador));
	}

	private void publicar(Consumer<ISessaoObservador> evento) {
		Objects.requireNonNull(evento);
		observadores.forEach(evento);
	}

	@Override
	public SessaoAutorizacoes criarAutorizacoes(Optional<SessaoIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		boolean coordenador = papel(Autorizacao.COORDENADOR);
		boolean aluno = papel(Autorizacao.ALUNO);
		var usuario = usuarioAtual();
		boolean monitorAtivo = aluno && candidaturaRepositorio.ehMonitorEmAlgumaDisciplina(
				usuario, Selecao.semestreAtual(relogio.agora().toLocalDate()));
		var existente =
				identificador
						.filter(repositorio::existePorIdentificador)
						.map(repositorio::buscarPorIdentificador);
		boolean participante = existente.map(s -> s.participa(usuario)).orElse(false);
		boolean monitor = existente.map(s -> s.getMonitor().equals(usuario)).orElse(false);
		return new SessaoAutorizacoes(
				false,
				coordenador || participante || aluno
						|| identificador.isEmpty() && papel(Autorizacao.PROFESSOR),
				false,
				coordenador || monitor,
				coordenador || monitor,
				coordenador || monitorAtivo,
				coordenador || monitor,
				!coordenador && aluno && existente.map(s -> s.getAlunos().contains(usuario)).orElse(false),
				coordenador || monitor,
				coordenador || monitor);
	}

	private boolean papel(Autorizacao papel) {
		return getSegurancaServico().possuiAutorizacao(papel.name());
	}

	private UsuarioIdentificador usuarioAtual() {
		return usuarioRepositorio
				.buscarPorEmail(new UsuarioEmail(getSegurancaServico().getUsuario()))
				.getIdentificador()
				.orElseThrow();
	}

	@Override
	protected void validarInclusao(Sessao a) {
		Objects.requireNonNull(a);
		Validate.isTrue(
				a.getIdentificador().isEmpty() && !a.getCancelada(), "Dados iniciais inválidos");
		validarDados(a, Optional.empty());
	}

	@Override
	protected void validarInclusaoAlteracao(Sessao a) {
		validarDados(a, Optional.empty());
	}

	private void validarDados(Sessao sessao, Optional<SessaoIdentificador> ignorada) {
		Objects.requireNonNull(sessao);
		Validate.validState(
				campusRepositorio.buscarPorIdentificador(sessao.getCampus()).estaAtivo(),
				"Campus inativo");
		Usuario professor = usuarioRepositorio.buscarPorIdentificador(sessao.getProfessor());
		Usuario monitor = usuarioRepositorio.buscarPorIdentificador(sessao.getMonitor());
		Validate.isTrue(
				professor.getPapel() == Autorizacao.PROFESSOR
						&& professor.getSituacao() == UsuarioSituacao.ATIVO,
				"Professor inválido ou inativo");
		Validate.isTrue(
				monitor.getPapel() == Autorizacao.ALUNO
						&& monitor.getSituacao() == UsuarioSituacao.ATIVO,
				"Monitor inválido ou inativo");
		var disciplina = disciplinaRepositorio.buscarPorNomeOuCodigo(sessao.getDisciplina());
		Curso cursoDisciplina = cursoRepositorio.buscarPorIdentificador(disciplina.getCurso());
		Validate.isTrue(ehDoCurso(monitor.getCurso(), cursoDisciplina), "Monitor não pertence ao curso da disciplina");
		Validate.isTrue(sessao.getInicio().isAfter(relogio.agora()), "A sessão deve começar no futuro");
		for (UsuarioIdentificador alunoId : sessao.getAlunos()) {
			Usuario aluno = usuarioRepositorio.buscarPorIdentificador(alunoId);
			Validate.isTrue(
					aluno.getPapel() == Autorizacao.ALUNO
							&& aluno.getSituacao() == UsuarioSituacao.ATIVO,
					"Participante inválido ou inativo");
			Validate.isTrue(
						ehDoCurso(aluno.getCurso(), cursoDisciplina)
							&& !alunoId.equals(sessao.getMonitor()),
				"O aluno deve pertencer ao curso da disciplina");
			Validate.validState(
					!repositorio.conflita(
							sessao.getMonitor(), alunoId, sessao.getInicio(), sessao.getFim(), ignorada),
					"Conflito na agenda");
		}
		if (!candidaturaRepositorio.ehMonitorAtivo(
				sessao.getMonitor(),
				disciplina.getIdentificador().orElseThrow(),
				Selecao.semestreAtual(relogio.agora().toLocalDate()))) {
			throw new NaoAutorizadoExcecao("Somente monitor aprovado na disciplina pode registrar sessão");
		}
	}

	/** Registra a sessão e notifica cada aluno participante. */
	public Sessao registrar(Sessao sessao) {
		Objects.requireNonNull(sessao);
		validarAutorizacao(Optional.empty(), SessaoAutorizacoes::getRegistrar);
		Validate.isTrue(
				papel(Autorizacao.COORDENADOR)
						|| sessao.getMonitor().equals(usuarioAtual())
							&& papel(Autorizacao.ALUNO),
				"O monitor só pode registrar as próprias sessões");
		validarInclusao(sessao);
		var cadastrada = repositorio.incluir(sessao);
		publicar(observador -> observador.sessaoRegistrada(cadastrada));
		return cadastrada;
	}

	public Sessao adicionarAluno(SessaoIdentificador id, UsuarioIdentificador alunoId) {
		Objects.requireNonNull(id);
		Objects.requireNonNull(alunoId);
		validarAutorizacao(Optional.of(id), SessaoAutorizacoes::getAdicionarAluno);
		validarExistencia(id);
		Sessao sessao = repositorio.buscarPorIdentificador(id);
		Validate.isTrue(papel(Autorizacao.COORDENADOR) || sessao.getMonitor().equals(usuarioAtual()),
				"Somente monitor ou coordenador gerencia os convidados");
		Validate.validState(!sessao.getCancelada(), "Sessão cancelada não aceita novos alunos");
		Validate.validState(relogio.agora().isBefore(sessao.getInicio()), "A sessão já começou");
		Usuario aluno = usuarioRepositorio.buscarPorIdentificador(alunoId);
		Curso cursoDisciplina = cursoRepositorio.buscarPorIdentificador(
				disciplinaRepositorio.buscarPorNomeOuCodigo(sessao.getDisciplina()).getCurso());
		Validate.isTrue(
				aluno.getPapel() == Autorizacao.ALUNO
						&& aluno.getSituacao() == UsuarioSituacao.ATIVO
						&& ehDoCurso(aluno.getCurso(), cursoDisciplina)
						&& !alunoId.equals(sessao.getMonitor()),
				"O aluno não pertence ao curso da disciplina");
		Validate.validState(
				!repositorio.conflita(
						sessao.getMonitor(), alunoId, sessao.getInicio(), sessao.getFim(), Optional.of(id)),
				"Conflito na agenda do aluno");
		Sessao atualizada = sessao.adicionarAluno(alunoId);
		repositorio.alterar(atualizada);
		publicar(observador -> observador.alunoIncluido(atualizada, alunoId));
		return atualizada;
	}

	public Sessao removerAluno(SessaoIdentificador id, UsuarioIdentificador alunoId) {
		Objects.requireNonNull(id);
		Objects.requireNonNull(alunoId);
		validarAutorizacao(Optional.of(id), SessaoAutorizacoes::getAdicionarAluno);
		validarExistencia(id);
		var sessao = repositorio.buscarPorIdentificador(id);
		Validate.isTrue(papel(Autorizacao.COORDENADOR) || sessao.getMonitor().equals(usuarioAtual()), "Somente monitor ou coordenador pode remover convidados");
		Validate.validState(!sessao.getCancelada() && relogio.agora().isBefore(sessao.getInicio()), "Só é possível remover aluno antes do início");
		var atualizada = sessao.removerAluno(alunoId);
		repositorio.alterar(atualizada);
		return atualizada;
	}

	public Sessao alterarDados(SessaoIdentificador id, br.com.cem.dominio.acesso.campus.CampusIdentificador campus,
			String sala) {
		Objects.requireNonNull(id);
		Objects.requireNonNull(campus);
		validarAutorizacao(Optional.of(id), SessaoAutorizacoes::getAlterarDados);
		validarExistencia(id);
		var sessao = repositorio.buscarPorIdentificador(id);
		Validate.isTrue(papel(Autorizacao.COORDENADOR) || sessao.getMonitor().equals(usuarioAtual()), "Somente monitor ou coordenador pode editar a sessão");
		Validate.validState(!sessao.getCancelada() && relogio.agora().isBefore(sessao.getInicio()), "Só é possível editar sessão futura não cancelada");
		Validate.validState(campusRepositorio.buscarPorIdentificador(campus).estaAtivo(), "Campus inativo");
		var atualizada = sessao.alterarDados(campus, sala);
		repositorio.alterar(atualizada);
		return atualizada;
	}

	public Sessao responder(SessaoIdentificador id, RespostaSessao resposta) {
		Objects.requireNonNull(id);
		Objects.requireNonNull(resposta);
		validarAutorizacao(Optional.of(id), SessaoAutorizacoes::getResponder);
		validarExistencia(id);
		var sessao = repositorio.buscarPorIdentificador(id);
		var aluno = usuarioAtual();
		Validate.isTrue(resposta.getAluno().equals(aluno), "Só é possível responder pela própria conta");
		Validate.validState(!sessao.getCancelada(), "Sessão cancelada não aceita respostas");
		resposta.getInicioSugerido().ifPresent(
				inicio -> Validate.isTrue(inicio.isAfter(relogio.agora()), "A sugestão deve estar no futuro"));
		var atualizada = sessao.responder(resposta, relogio.agora());
		repositorio.alterar(atualizada);
		publicar(observador -> observador.respostaRecebida(atualizada, resposta));
		return atualizada;
	}

	public Sessao remarcar(
			SessaoIdentificador id, LocalDateTime novoInicio, LocalDateTime novoFim) {
		Objects.requireNonNull(id);
		Objects.requireNonNull(novoInicio);
		Objects.requireNonNull(novoFim);
		validarAutorizacao(Optional.of(id), SessaoAutorizacoes::getRemarcar);
		validarExistencia(id);
		var sessao = repositorio.buscarPorIdentificador(id);
		Validate.isTrue(papel(Autorizacao.COORDENADOR) || sessao.getMonitor().equals(usuarioAtual()),
				"Somente monitor ou coordenador pode remarcar a sessão");
		Validate.validState(!sessao.getCancelada(), "Sessão cancelada não pode ser remarcada");
		Validate.isTrue(novoInicio.isAfter(relogio.agora()), "O novo horário precisa estar no futuro");
		validarConflitos(sessao, novoInicio, novoFim, Optional.of(id));
		var remarcada = sessao.remarcar(novoInicio, novoFim);
		repositorio.alterar(remarcada);
		publicar(observador -> observador.sessaoRemarcada(remarcada));
		return remarcada;
	}

	public Sessao remarcarParaSugestao(SessaoIdentificador id, UsuarioIdentificador alunoId) {
		Objects.requireNonNull(id);
		Objects.requireNonNull(alunoId);
		validarAutorizacao(Optional.of(id), SessaoAutorizacoes::getRemarcar);
		validarExistencia(id);
		var sessao = repositorio.buscarPorIdentificador(id);
		Validate.isTrue(papel(Autorizacao.COORDENADOR) || sessao.getMonitor().equals(usuarioAtual()),
				"Somente monitor ou coordenador pode remarcar a sessão");
		Validate.validState(!sessao.getCancelada(), "Sessão cancelada não pode ser remarcada");
		var resposta =
				sessao.getRespostas().stream()
						.filter(r -> r.getAluno().equals(alunoId))
						.findFirst()
						.orElseThrow();
		Validate.isTrue(
				resposta.getSituacao() == SituacaoRespostaSessao.NAO_VAI_PARTICIPAR,
				"O aluno não informou que não poderá participar");
		LocalDateTime novoInicio = resposta.getInicioSugerido().orElseThrow();
		LocalDateTime novoFim = novoInicio.plus(java.time.Duration.between(sessao.getInicio(), sessao.getFim()));
		Validate.isTrue(novoInicio.isAfter(relogio.agora()), "A sugestão precisa estar no futuro");
		validarConflitos(sessao, novoInicio, novoFim, Optional.of(id));
		var remarcada = sessao.remarcar(novoInicio, novoFim);
		repositorio.alterar(remarcada);
		publicar(observador -> observador.sessaoRemarcada(remarcada));
		return remarcada;
	}

	private void validarConflitos(
			Sessao sessao,
			LocalDateTime inicio,
			LocalDateTime fim,
			Optional<SessaoIdentificador> ignorada) {
		for (UsuarioIdentificador aluno : sessao.getAlunos()) {
			Validate.validState(
					!repositorio.conflita(sessao.getMonitor(), aluno, inicio, fim, ignorada),
					"Conflito na agenda");
		}
	}

	private static boolean ehDoCurso(String cursoUsuario, Curso curso) {
		return cursoUsuario != null
				&& (cursoUsuario.strip().equalsIgnoreCase(curso.getNome().strip())
						|| cursoUsuario.strip().equalsIgnoreCase(curso.getSigla().strip()));
	}

	public void cancelar(SessaoIdentificador id) {
		Objects.requireNonNull(id);
		validarAutorizacao(Optional.of(id), SessaoAutorizacoes::getCancelar);
		validarExistencia(id);
		var sessao = repositorio.buscarPorIdentificador(id);
		repositorio.bloquearAgenda(sessao.getMonitor());
		var cancelada = sessao.cancelar();
		repositorio.alterar(cancelada);
		publicar(observador -> observador.sessaoCancelada(cancelada));
	}

	@Override
	protected void validarExclusao(SessaoIdentificador id) {
		Objects.requireNonNull(id);
		var sessao = repositorio.buscarPorIdentificador(id);
		Validate.isTrue(papel(Autorizacao.COORDENADOR) || sessao.getMonitor().equals(usuarioAtual()), "Somente monitor ou coordenador pode excluir a sessão");
		Validate.validState(relogio.agora().isBefore(sessao.getInicio()), "Só é possível excluir sessão antes do início");
		Validate.validState(!sessao.getCancelada(), "Sessão cancelada deve permanecer no histórico");
	}

}
