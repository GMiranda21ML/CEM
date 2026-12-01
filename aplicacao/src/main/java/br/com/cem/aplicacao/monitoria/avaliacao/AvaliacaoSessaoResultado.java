package br.com.cem.aplicacao.monitoria.avaliacao;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;

public final class AvaliacaoSessaoResultado {
	private final IConsultaResultado<AvaliacaoProjecao> avaliacoes;
	private final double media;
	private final boolean prazoAberto;
	private final Optional<AvaliacaoProjecao> minhaAvaliacao;

	public AvaliacaoSessaoResultado(IConsultaResultado<AvaliacaoProjecao> avaliacoes, double media,
			boolean prazoAberto, Optional<AvaliacaoProjecao> minhaAvaliacao) {
		this.avaliacoes = Objects.requireNonNull(avaliacoes);
		this.media = media;
		this.prazoAberto = prazoAberto;
		this.minhaAvaliacao = Objects.requireNonNull(minhaAvaliacao);
	}

	public IConsultaResultado<AvaliacaoProjecao> getAvaliacoes() {
		return avaliacoes;
	}

	public double getMedia() {
		return media;
	}

	public boolean isPrazoAberto() {
		return prazoAberto;
	}

	public Optional<AvaliacaoProjecao> getMinhaAvaliacao() {
		return minhaAvaliacao;
	}
}
