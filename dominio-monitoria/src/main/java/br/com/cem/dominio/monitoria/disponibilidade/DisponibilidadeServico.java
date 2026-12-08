package br.com.cem.dominio.monitoria.disponibilidade;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.campus.spi.ICampusRepositorio;
import br.com.cem.dominio.acesso.disciplina.spi.IDisciplinaRepositorio;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.monitoria.candidatura.spi.ICandidaturaRepositorio;
import br.com.cem.dominio.monitoria.disponibilidade.spi.IDisponibilidadeRepositorio;
import br.com.cem.dominio.monitoria.selecao.Selecao;
import br.com.cem.dominio.spi.IRelogioServico;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

import org.apache.commons.lang3.Validate;

import java.util.Objects;
import java.util.Optional;
import java.time.Duration;
import java.time.LocalTime;

public final class DisponibilidadeServico
		extends AgregadoServicoAbstrato<
				DisponibilidadeIdentificador,
				Disponibilidade,
				AgregadoAutorizacoes<Disponibilidade>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO =
			"Não existe disponibilidade com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO =
			"Já existe disponibilidade com o identificador %s";
	private final IDisponibilidadeRepositorio repositorio;
	private final IUsuarioRepositorio usuarioRepositorio;
	private final ICampusRepositorio campusRepositorio;
	private final IDisciplinaRepositorio disciplinaRepositorio;
	private final ICandidaturaRepositorio candidaturaRepositorio;
	private final IRelogioServico relogio;

	public DisponibilidadeServico(
			ISegurancaServico seguranca,
			IDisponibilidadeRepositorio repositorio,
			IUsuarioRepositorio usuarioRepositorio,
			ICampusRepositorio campusRepositorio,
			IDisciplinaRepositorio disciplinaRepositorio,
			ICandidaturaRepositorio candidaturaRepositorio,
			IRelogioServico relogio) {
		super(seguranca, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorio = Objects.requireNonNull(repositorio);
		this.usuarioRepositorio = Objects.requireNonNull(usuarioRepositorio);
		this.campusRepositorio = Objects.requireNonNull(campusRepositorio);
		this.disciplinaRepositorio = Objects.requireNonNull(disciplinaRepositorio);
		this.candidaturaRepositorio = Objects.requireNonNull(candidaturaRepositorio);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public AgregadoAutorizacoes<Disponibilidade> criarAutorizacoes(
			Optional<DisponibilidadeIdentificador> identificador) {
		Objects.requireNonNull(identificador);
		boolean coord = papel(Autorizacao.COORDENADOR);
		boolean proprio =
				identificador.isEmpty()
						|| !repositorio.existePorIdentificador(identificador.get())
						|| repositorio
								.buscarPorIdentificador(identificador.get())
								.getMonitor()
								.equals(usuarioAtual());
		boolean monitorAtivo = papel(Autorizacao.ALUNO) && candidaturaRepositorio.ehMonitorEmAlgumaDisciplina(
				usuarioAtual(), br.com.cem.dominio.monitoria.selecao.Selecao.semestreAtual(relogio.agora().toLocalDate()));
		return new AgregadoAutorizacoes<>(
				coord || monitorAtivo,
				coord || papel(Autorizacao.ALUNO),
				coord || monitorAtivo && proprio,
				coord || monitorAtivo && proprio);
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
	protected void validarInclusao(Disponibilidade a) {
		Objects.requireNonNull(a);
		Validate.isTrue(a.getIdentificador().isEmpty(), "Identificador gerado automaticamente");
		validarDados(a);
	}

	@Override
	protected void validarInclusaoAlteracao(Disponibilidade a) {
		validarDados(a);
	}

	private void validarDados(Disponibilidade a) {
		Objects.requireNonNull(a);
		Validate.isTrue(
				papel(Autorizacao.COORDENADOR) || a.getMonitor().equals(usuarioAtual()),
				"Somente o monitor pode manter sua disponibilidade");
		Validate.isTrue(
				usuarioRepositorio.buscarPorIdentificador(a.getMonitor()).getPapel()
						== Autorizacao.ALUNO,
				"Monitor deve ser aluno");
		Validate.validState(
				campusRepositorio.buscarPorIdentificador(a.getCampus()).estaAtivo(),
				"Campus inativo");
		Validate.isTrue(
				!a.getInicio().isBefore(LocalTime.of(7, 0))
						&& !a.getFim().isAfter(LocalTime.of(22, 0)),
				"A disponibilidade deve estar entre 7h e 22h");
		var existentes = repositorio.listarDoMonitor(a.getMonitor());
		long minutosExistentes = 0;
		for (Disponibilidade existente : existentes) {
			if (a.getIdentificador().equals(existente.getIdentificador())) continue;
			Validate.isTrue(
					existente.getDiaSemana() != a.getDiaSemana()
							|| !a.getInicio().isBefore(existente.getFim())
							|| !a.getFim().isAfter(existente.getInicio()),
					"Disponibilidades semanais não podem se sobrepor");
			minutosExistentes +=
					Duration.between(existente.getInicio(), existente.getFim()).toMinutes();
		}
		long minutosNovos = Duration.between(a.getInicio(), a.getFim()).toMinutes();
		Validate.isTrue(
				minutosExistentes + minutosNovos <= Duration.ofHours(20).toMinutes(),
				"A disponibilidade não pode ultrapassar 20 horas semanais");
		var disciplina = disciplinaRepositorio.buscarPorNomeOuCodigo(a.getDisciplina());
		if (!candidaturaRepositorio.ehMonitorAtivo(
				a.getMonitor(),
				disciplina.getIdentificador().orElseThrow(),
				Selecao.semestreAtual(relogio.agora().toLocalDate()))) {
			throw new NaoAutorizadoExcecao("Somente monitor aprovado na disciplina pode cadastrar disponibilidade");
		}
	}
}
