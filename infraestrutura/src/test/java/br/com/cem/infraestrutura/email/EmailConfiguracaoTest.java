package br.com.cem.infraestrutura.email;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.mail.javamail.JavaMailSender;

class EmailConfiguracaoTest {
	private final EmailConfiguracao configuracao = new EmailConfiguracao();

	@SuppressWarnings("unchecked")
	private final ObjectProvider<JavaMailSender> mailSenderProvider = mock(ObjectProvider.class);

	@Test
	void semHostConfiguradoUsaConsoleMesmoComJavaMailSenderPadraoDoSpringBoot() {
		var enviador = configuracao.enviadorEmailServico(mailSenderProvider, "");

		assertThat(enviador).isInstanceOf(EnviadorEmailTolerante.class);
		var comAssinatura = (EnviadorEmailDecorador) enviador;
		assertThat(comAssinatura.getDecorado()).isInstanceOf(EnviadorEmailComAssinatura.class);
		var base = ((EnviadorEmailDecorador) comAssinatura.getDecorado()).getDecorado();
		assertThat(base).isInstanceOf(EnviadorEmailConsole.class);
	}

	@Test
	void comHostConfiguradoUsaSmtp() {
		var mailSender = mock(JavaMailSender.class);
		org.mockito.Mockito.when(mailSenderProvider.getObject()).thenReturn(mailSender);

		var enviador = configuracao.enviadorEmailServico(mailSenderProvider, "smtp.gmail.com");

		var comAssinatura = (EnviadorEmailDecorador) enviador;
		var base = ((EnviadorEmailDecorador) comAssinatura.getDecorado()).getDecorado();
		assertThat(base).isInstanceOf(EnviadorEmailSmtp.class);
	}
}
