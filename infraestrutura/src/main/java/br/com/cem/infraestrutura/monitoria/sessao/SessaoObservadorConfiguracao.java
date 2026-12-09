package br.com.cem.infraestrutura.monitoria.sessao;

import br.com.cem.dominio.comunicacao.notificacao.spi.INotificacaoSessaoServico;
import br.com.cem.dominio.monitoria.sessao.EmailSessaoObservador;
import br.com.cem.dominio.monitoria.sessao.ISessaoObservador;
import br.com.cem.dominio.monitoria.sessao.NotificacaoSessaoObservador;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.spi.IEnviadorEmailServico;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class SessaoObservadorConfiguracao {
	@Bean
	ISessaoObservador emailSessaoObservador(IEnviadorEmailServico email, IUsuarioRepositorio usuarios) {
		return new EmailSessaoObservador(email, usuarios);
	}

	@Bean
	ISessaoObservador notificacaoSessaoObservador(INotificacaoSessaoServico notificacoes) {
		return new NotificacaoSessaoObservador(notificacoes);
	}
}
