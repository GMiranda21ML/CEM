package br.com.cem.aplicacao.comunicacao.notificacao;

import br.com.cem.aplicacao.comunicacao.notificacao.spi.INotificacaoAplicacaoRepositorio;
import br.com.cem.dominio.comunicacao.notificacao.Notificacao;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoAutorizacoes;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoServico;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;

public final class NotificacaoAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<NotificacaoIdentificador,
		Notificacao, NotificacaoAutorizacoes, NotificacaoProjecao, NotificacaoConsulta> {
	public NotificacaoAplicacaoServico(INotificacaoAplicacaoRepositorio repositorio, NotificacaoServico servico) {
		super(repositorio, servico);
	}
}
