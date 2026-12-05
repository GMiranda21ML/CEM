package br.com.cem.dominio.comunicacao.notificacao.spi;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;

public interface IMonitorNotificacaoServico {
	boolean eMonitor(UsuarioIdentificador usuario);
}
