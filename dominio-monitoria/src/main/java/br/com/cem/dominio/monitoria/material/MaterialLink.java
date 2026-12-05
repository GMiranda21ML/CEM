package br.com.cem.dominio.monitoria.material;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorRegexAbstrato;

public final class MaterialLink extends ObjetoValorRegexAbstrato {
	public static final int TAMANHO = 500;

	private static final String FORMATO = "https?://.+";

	private static final String MENSAGEM = "Informe um link válido, começando com http:// ou https://";

	public MaterialLink(String valor) {
		super(valor, FORMATO, MENSAGEM);
		Validate.isTrue(valor.length() <= TAMANHO, "Link maior que %d caracteres", TAMANHO);
	}
}
