package br.com.cem.ui.backend.monitoria.sessao;

import org.apache.commons.lang3.Validate;

public record AlterarDadosSessaoRequisicao(String campus, String sala) {
	public AlterarDadosSessaoRequisicao {
		Validate.notBlank(campus, "Campus obrigatório");
		Validate.notBlank(sala, "Sala obrigatória");
	}
}
