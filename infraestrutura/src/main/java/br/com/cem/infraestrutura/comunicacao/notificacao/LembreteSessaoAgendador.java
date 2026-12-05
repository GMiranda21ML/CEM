package br.com.cem.infraestrutura.comunicacao.notificacao;

import br.com.cem.dominio.comunicacao.notificacao.NotificacaoServico;
import br.com.cem.dominio.monitoria.sessao.Sessao;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;
import br.com.cem.dominio.spi.IRelogioServico;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Objects;

/** Gera os lembretes de 24h e 1h antes de cada sessão agendada (RN004 do F004). */
@Component
public final class LembreteSessaoAgendador {
	private static final long JANELA_MINUTOS = 24 * 60 + 5;
	private static final long INTERVALO_EXECUCAO_MS = 15 * 60 * 1000;

	private final ISessaoRepositorio sessoes;
	private final NotificacaoServico notificacaoServico;
	private final IRelogioServico relogio;

	public LembreteSessaoAgendador(ISessaoRepositorio sessoes, NotificacaoServico notificacaoServico,
			IRelogioServico relogio) {
		this.sessoes = Objects.requireNonNull(sessoes);
		this.notificacaoServico = Objects.requireNonNull(notificacaoServico);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Scheduled(fixedRate = INTERVALO_EXECUCAO_MS)
	public void verificar() {
		var agora = relogio.agora();
		var limite = agora.plusMinutes(JANELA_MINUTOS);
		for (Sessao sessao : sessoes.listarFuturas(agora, limite)) {
			notificacaoServico.verificarLembrete(sessao.getIdentificador().orElseThrow().toString(),
					sessao.getDisciplina(), sessao.getMonitor(), sessao.getAlunos(), sessao.getInicio(),
					sessao.getCancelada());
		}
	}
}
