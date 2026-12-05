package br.com.cem.dominio.monitoria.material;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class MaterialIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public MaterialIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do material em branco"));
	}
}
