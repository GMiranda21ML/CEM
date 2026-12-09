package br.com.cem.infraestrutura.comunicacao.notificacao;

import br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoProjecao;
import br.com.cem.dominio.comunicacao.notificacao.TipoNotificacao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface INotificacaoRepositorioJpa extends JpaRepository<NotificacaoJpa, Long> {
	@Query("select count(n) > 0 from NotificacaoJpa n"
			+ " where n.sessaoReferencia = :sessaoReferencia and n.tipo = :tipo")
	boolean existeParaSessao(String sessaoReferencia, TipoNotificacao tipo);

	@Query("select n from NotificacaoJpa n where n.destinatario.identificador = :destinatario"
			+ " and (:apenasNaoLidas = false or n.lida = false) order by n.criadaEm desc")
	List<NotificacaoJpa> listarPorDestinatario(Long destinatario, boolean apenasNaoLidas);

	@Query(
			"""
			select new br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoProjecao(n.identificador, n.tipo, n.titulo, n.texto, n.sessaoReferencia, n.lida, n.criadaEm)
			  from NotificacaoJpa n
			 where n.destinatario.identificador = :destinatario
			   and (:apenasNaoLidas = false or n.lida = false)
			""")
	Page<NotificacaoProjecao> pesquisar(Long destinatario, boolean apenasNaoLidas, Pageable pageable);

	@Query(
			"""
			select new br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoProjecao(n.identificador, n.tipo, n.titulo, n.texto, n.sessaoReferencia, n.lida, n.criadaEm)
			  from NotificacaoJpa n
			 where n.remetente.identificador = :remetente
			""")
	Page<NotificacaoProjecao> pesquisarEnviadasPorMim(Long remetente, Pageable pageable);
}
