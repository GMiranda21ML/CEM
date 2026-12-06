package br.com.cem.dominio.comunicacao.certificado;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class CertificadoAutorizacoes extends AgregadoAutorizacoes<Certificado> {
	private final boolean emitir;
	private final boolean consultarProprios;

	public CertificadoAutorizacoes(boolean incluir, boolean buscar, boolean alterar, boolean excluir, boolean emitir,
			boolean consultarProprios) {
		super(incluir, buscar, alterar, excluir);
		this.emitir = emitir;
		this.consultarProprios = consultarProprios;
	}

	public boolean getEmitir() {
		return emitir;
	}

	public boolean getConsultarProprios() {
		return consultarProprios;
	}
}
