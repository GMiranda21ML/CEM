package br.com.cem.dominio.monitoria.sessao;

import br.com.cem.dominio.comunicacao.notificacao.spi.INotificacaoSessaoServico;

import java.util.Objects;

/** Observador que encaminha os eventos de sessão ao subdomínio de comunicação. */
public final class NotificacaoSessaoObservador implements ISessaoObservador {
	private final INotificacaoSessaoServico notificacoes;

	public NotificacaoSessaoObservador(INotificacaoSessaoServico notificacoes) {
		this.notificacoes = Objects.requireNonNull(notificacoes);
	}

	@Override
	public void sessaoRegistrada(Sessao sessao) {
		Objects.requireNonNull(sessao);
		notificacoes.notificarAgendamento(
				identificador(sessao), sessao.getDisciplina(), sessao.getMonitor(), sessao.getAlunos());
	}

	@Override
	public void alunoIncluido(Sessao sessao, br.com.cem.dominio.acesso.usuario.UsuarioIdentificador aluno) {
		Objects.requireNonNull(sessao);
		notificacoes.notificarInclusaoAluno(identificador(sessao), sessao.getDisciplina(), Objects.requireNonNull(aluno));
	}

	@Override
	public void respostaRecebida(Sessao sessao, RespostaSessao resposta) {
		Objects.requireNonNull(sessao);
		Objects.requireNonNull(resposta);
		var detalhe = resposta.getSituacao().name()
				+ resposta.getMotivo().map(motivo -> "; motivo: " + motivo).orElse("")
				+ resposta.getInicioSugerido().map(inicio -> "; horário sugerido: " + inicio).orElse("");
		notificacoes.notificarResposta(
				identificador(sessao), sessao.getDisciplina(), sessao.getMonitor(), detalhe);
	}

	@Override
	public void sessaoRemarcada(Sessao sessao) {
		Objects.requireNonNull(sessao);
		notificacoes.notificarAlteracao(
				identificador(sessao), sessao.getDisciplina(), sessao.getMonitor(), sessao.getAlunos());
	}

	@Override
	public void sessaoCancelada(Sessao sessao) {
		Objects.requireNonNull(sessao);
		notificacoes.notificarCancelamento(
				identificador(sessao), sessao.getDisciplina(), sessao.getMonitor(), sessao.getAlunos());
	}

	private static String identificador(Sessao sessao) {
		return sessao.getIdentificador().orElseThrow().toString();
	}
}
