package br.com.cem.aplicacao.monitoria.avaliacao;

import java.util.List;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.aplicacao.IConsultaResultado;

public record AvaliacaoPainel(List<SessaoPendenteProjecao> pendentes, IConsultaResultado<AvaliacaoProjecao> avaliadas) {
	public AvaliacaoPainel {
		pendentes = List.copyOf(pendentes);
		Objects.requireNonNull(avaliadas);
	}
}
