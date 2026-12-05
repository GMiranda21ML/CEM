package br.com.cem.dominio.comunicacao.notificacao;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class NotificacaoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public NotificacaoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da notificação em branco"));
	}
}
