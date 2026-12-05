package br.com.cem.infraestrutura.comunicacao.notificacao;

import br.com.cem.dominio.comunicacao.notificacao.TipoNotificacao;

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
}
