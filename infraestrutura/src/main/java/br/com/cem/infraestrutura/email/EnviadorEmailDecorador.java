package br.com.cem.infraestrutura.email;

import java.util.Objects;

import br.com.cem.dominio.spi.IEnviadorEmailServico;

/** Decorador base: guarda o enviador decorado e repassa o envio para ele. */
public abstract class EnviadorEmailDecorador implements IEnviadorEmailServico {
	private final IEnviadorEmailServico decorado;

	protected EnviadorEmailDecorador(IEnviadorEmailServico decorado) {
		this.decorado = Objects.requireNonNull(decorado);
	}

	protected IEnviadorEmailServico getDecorado() {
		return decorado;
	}

	@Override
	public void enviar(String destinatario, String assunto, String corpo) {
		decorado.enviar(destinatario, assunto, corpo);
	}
}
