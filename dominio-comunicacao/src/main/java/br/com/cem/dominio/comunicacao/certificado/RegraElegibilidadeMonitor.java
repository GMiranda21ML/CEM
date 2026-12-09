package br.com.cem.dominio.comunicacao.certificado;

import java.util.Objects;

public final class RegraElegibilidadeMonitor extends RegraElegibilidadeCertificado {
	public static final long MINIMO_MINUTOS = 1;
	public static final String MENSAGEM_INELEGIVEL =
			"O monitor precisa ter ministrado tempo efetivo em sessão realizada";

	@Override
	protected long medir(EvidenciaCertificacao evidencia) {
		return Objects.requireNonNull(evidencia).cargaHorariaMinutos();
	}

	@Override
	protected long minimoExigido() {
		return MINIMO_MINUTOS;
	}

	@Override
	protected String mensagemInelegivel() {
		return MENSAGEM_INELEGIVEL;
	}
}
