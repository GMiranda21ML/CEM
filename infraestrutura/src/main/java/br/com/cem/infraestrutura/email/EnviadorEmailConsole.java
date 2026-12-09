package br.com.cem.infraestrutura.email;

import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import br.com.cem.dominio.spi.IEnviadorEmailServico;

/**
 * Só escreve o e-mail no log, sem enviar de verdade. Usado quando não há SMTP configurado,
 * para que o backend suba numa máquina sem conta Gmail (ex.: a do professor).
 */
public class EnviadorEmailConsole implements IEnviadorEmailServico {
	private static final Logger LOG = LoggerFactory.getLogger(EnviadorEmailConsole.class);

	@Override
	public void enviar(String destinatario, String assunto, String corpo) {
		Objects.requireNonNull(destinatario);
		Objects.requireNonNull(assunto);
		Objects.requireNonNull(corpo);

		LOG.info("E-mail simulado (sem SMTP configurado)\nPara: {}\nAssunto: {}\n{}", destinatario, assunto, corpo);
	}
}
