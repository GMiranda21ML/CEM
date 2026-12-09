package br.com.cem.dominio.comunicacao.certificado;

import java.util.Objects;

public final class RegraElegibilidadeAluno extends RegraElegibilidadeCertificado {
	public static final long MINIMO_SESSOES = 5;
	public static final String MENSAGEM_INELEGIVEL =
			"O aluno precisa ter pelo menos cinco presenças em sessões realizadas";

	@Override
	protected long medir(EvidenciaCertificacao evidencia) {
		return Objects.requireNonNull(evidencia).quantidadeSessoes();
	}

	@Override
	protected long minimoExigido() {
		return MINIMO_SESSOES;
	}

	@Override
	protected String mensagemInelegivel() {
		return MENSAGEM_INELEGIVEL;
	}
}
