package br.com.cem.infraestrutura.comunicacao.notificacao;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.spi.IMonitorNotificacaoServico;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;

import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public final class MonitorNotificacaoServico implements IMonitorNotificacaoServico {
	private final ISessaoRepositorio sessoes;

	public MonitorNotificacaoServico(ISessaoRepositorio sessoes) {
		this.sessoes = Objects.requireNonNull(sessoes);
	}

	@Override
	public boolean eMonitor(UsuarioIdentificador usuario) {
		return sessoes.existePorMonitor(Objects.requireNonNull(usuario));
	}
}
