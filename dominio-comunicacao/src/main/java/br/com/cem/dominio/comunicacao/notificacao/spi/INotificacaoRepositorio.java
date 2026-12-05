package br.com.cem.dominio.comunicacao.notificacao.spi;

import java.util.Collection;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.Notificacao;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.TipoNotificacao;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface INotificacaoRepositorio extends IAgregadoRepositorio<NotificacaoIdentificador, Notificacao> {
	boolean existeParaSessao(String sessaoReferencia, TipoNotificacao tipo);

	Collection<Notificacao> listarPorDestinatario(UsuarioIdentificador destinatario, boolean apenasNaoLidas);
}
