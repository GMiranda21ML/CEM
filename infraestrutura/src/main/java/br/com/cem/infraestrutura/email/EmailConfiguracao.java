package br.com.cem.infraestrutura.email;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;

import br.com.cem.dominio.spi.IEnviadorEmailServico;

/**
 * Monta o enviador de e-mail com Decorator. O Spring Boot sempre cria um
 * {@link JavaMailSender} padrão, mesmo sem application-local.properties, então a decisão não
 * pode ser "o bean existe?" — é "existe um host de SMTP configurado?". Sem
 * spring.mail.host, usa o console em vez do SMTP, para o backend subir mesmo assim numa
 * máquina sem conta Gmail.
 */
@Configuration
public class EmailConfiguracao {
	@Bean
	public IEnviadorEmailServico enviadorEmailServico(ObjectProvider<JavaMailSender> mailSenderProvider,
			@Value("${spring.mail.host:}") String host) {
		IEnviadorEmailServico base = host.isBlank() ? new EnviadorEmailConsole()
				: new EnviadorEmailSmtp(mailSenderProvider.getObject());
		return new EnviadorEmailTolerante(new EnviadorEmailComAssinatura(base));
	}
}
