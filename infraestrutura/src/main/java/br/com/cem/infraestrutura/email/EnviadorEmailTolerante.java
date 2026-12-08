package br.com.cem.infraestrutura.email;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.cem.dominio.spi.IEnviadorEmailServico;

/**
 * Captura qualquer falha no envio e só registra no log, para que uma falha de e-mail não
 * desfaça um cadastro ou um convite.
 */
public class EnviadorEmailTolerante extends EnviadorEmailDecorador {
	private static final Logger LOG = LoggerFactory.getLogger(EnviadorEmailTolerante.class);

	public EnviadorEmailTolerante(IEnviadorEmailServico decorado) {
		super(decorado);
	}

	@Override
	public void enviar(String destinatario, String assunto, String corpo) {
		try {
			super.enviar(destinatario, assunto, corpo);
		} catch (RuntimeException excecao) {
			LOG.warn("Falha ao enviar e-mail para {}: {}", destinatario, excecao.getMessage());
		}
	}
}
