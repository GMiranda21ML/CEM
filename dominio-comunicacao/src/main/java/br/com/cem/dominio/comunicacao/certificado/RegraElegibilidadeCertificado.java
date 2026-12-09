package br.com.cem.dominio.comunicacao.certificado;

import java.util.Objects;

import org.apache.commons.lang3.Validate;

public abstract class RegraElegibilidadeCertificado {
	public static RegraElegibilidadeCertificado para(CertificadoTipo tipo) {
		Objects.requireNonNull(tipo);
		return switch (tipo) {
		case ALUNO -> new RegraElegibilidadeAluno();
		case MONITOR -> new RegraElegibilidadeMonitor();
		};
	}

	public final void verificar(EvidenciaCertificacao evidencia) {
		Objects.requireNonNull(evidencia);
		Validate.validState(medir(evidencia) >= minimoExigido(), mensagemInelegivel());
	}

	protected abstract long medir(EvidenciaCertificacao evidencia);

	protected abstract long minimoExigido();

	protected abstract String mensagemInelegivel();
}
