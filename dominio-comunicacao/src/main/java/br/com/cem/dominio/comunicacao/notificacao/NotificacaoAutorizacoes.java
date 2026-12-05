package br.com.cem.dominio.comunicacao.notificacao;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class NotificacaoAutorizacoes extends AgregadoAutorizacoes<Notificacao> {
	private final boolean enviarManual;
	private final boolean marcarComoLida;

	public NotificacaoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir,
			boolean enviarManual, boolean marcarComoLida) {
		super(incluir, buscar, alterar, excluir);

		this.enviarManual = enviarManual;
		this.marcarComoLida = marcarComoLida;
	}

	public boolean getEnviarManual() {
		return enviarManual;
	}

	public boolean getMarcarComoLida() {
		return marcarComoLida;
	}
}
