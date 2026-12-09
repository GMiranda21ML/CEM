package br.com.cem.infraestrutura.email;

import java.util.Objects;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import br.com.cem.dominio.spi.IEnviadorEmailServico;

/** Envia e-mail de verdade, via SMTP. Usado quando há um {@link JavaMailSender} configurado. */
public class EnviadorEmailSmtp implements IEnviadorEmailServico {
	private final JavaMailSender mailSender;

	public EnviadorEmailSmtp(JavaMailSender mailSender) {
		this.mailSender = Objects.requireNonNull(mailSender);
	}

	@Override
	public void enviar(String destinatario, String assunto, String corpo) {
		Objects.requireNonNull(destinatario);
		Objects.requireNonNull(assunto);
		Objects.requireNonNull(corpo);

		var mensagem = new SimpleMailMessage();
		mensagem.setTo(destinatario);
		mensagem.setSubject(assunto);
		mensagem.setText(corpo);
		mailSender.send(mensagem);
	}
}
