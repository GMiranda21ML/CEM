package br.com.cem.aplicacao.comunicacao.notificacao;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class NotificacaoConsulta extends Consulta<NotificacaoOrdenacao> {
	private final Optional<Boolean> apenasNaoLidas;
	private final Optional<Boolean> enviadasPorMim;

	public NotificacaoConsulta(Optional<NotificacaoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<Boolean> apenasNaoLidas) {
		this(ordenacao, descendente, indicePagina, tamanhoPagina, apenasNaoLidas, Optional.empty());
	}

	public NotificacaoConsulta(Optional<NotificacaoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<Boolean> apenasNaoLidas,
			Optional<Boolean> enviadasPorMim) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.apenasNaoLidas = Objects.requireNonNull(apenasNaoLidas);
		this.enviadasPorMim = Objects.requireNonNull(enviadasPorMim);
	}

	public Optional<Boolean> getApenasNaoLidas() {
		return apenasNaoLidas;
	}

	public Optional<Boolean> getEnviadasPorMim() {
		return enviadasPorMim;
	}
}
