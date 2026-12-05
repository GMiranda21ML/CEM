package br.com.cem.aplicacao.comunicacao.notificacao;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class NotificacaoConsulta extends Consulta<NotificacaoOrdenacao> {
	private final Optional<Boolean> apenasNaoLidas;

	public NotificacaoConsulta(Optional<NotificacaoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<Boolean> apenasNaoLidas) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.apenasNaoLidas = Objects.requireNonNull(apenasNaoLidas);
	}

	public Optional<Boolean> getApenasNaoLidas() {
		return apenasNaoLidas;
	}
}
