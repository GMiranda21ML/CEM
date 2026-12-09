package br.com.cem.infraestrutura.email;

import java.util.Objects;

import br.com.cem.dominio.spi.IEnviadorEmailServico;

/** Acrescenta a assinatura do CEM ao corpo antes de repassar o envio. */
public class EnviadorEmailComAssinatura extends EnviadorEmailDecorador {
	private static final String ASSINATURA = "\n\n--\nCEM · Central de Monitoria e Mentoria";

	public EnviadorEmailComAssinatura(IEnviadorEmailServico decorado) {
		super(decorado);
	}

	@Override
	public void enviar(String destinatario, String assunto, String corpo) {
		Objects.requireNonNull(corpo);
		super.enviar(destinatario, assunto, corpo + ASSINATURA);
	}
}
