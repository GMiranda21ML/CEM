package br.com.cem.dominio.comunicacao.notificacao.spi;

import java.util.Collection;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;

public interface IDestinatariosNotificacaoServico {
	Collection<UsuarioIdentificador> listarAtivosPorPapel(Autorizacao papel);
}
