package br.com.cem.aplicacao.monitoria.material;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class MaterialConsulta extends Consulta<MaterialOrdenacao> {
	private final Optional<String> sessao;

	public MaterialConsulta(Optional<MaterialOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> sessao) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
		this.sessao = Objects.requireNonNull(sessao);
	}

	public Optional<String> getSessao() {
		return sessao;
	}
}
