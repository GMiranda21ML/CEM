package br.com.cem.aplicacao.comunicacao.notificacao.spi;

import br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoConsulta;
import br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoProjecao;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface INotificacaoAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<NotificacaoProjecao, NotificacaoConsulta> {}
