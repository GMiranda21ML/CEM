package br.com.cem.ui.backend.comunicacao.notificacao;

import java.util.Objects;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoAplicacaoServico;
import br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoConsulta;
import br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoProjecao;
import br.com.cem.dominio.comunicacao.notificacao.Notificacao;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoAutorizacoes;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoServico;

import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "comunicacao/notificacao")
public class NotificacaoControlador extends
		AgregadoControladorAbstrato<NotificacaoIdentificador, Notificacao, NotificacaoAutorizacoes, NotificacaoProjecao, NotificacaoConsulta> {
	private final NotificacaoServico servico;

	public NotificacaoControlador(NotificacaoServico servico, NotificacaoAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
	}

	@PostMapping("enviar-manual")
	public void enviarManual(@RequestBody EnviarManualRequisicao requisicao) {
		Objects.requireNonNull(requisicao);

		servico.enviarManual(requisicao.papeis(), requisicao.titulo(), requisicao.texto());
	}

	@PostMapping("{identificador}/marcar-como-lida")
	public void marcarComoLida(@PathVariable NotificacaoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.marcarComoLida(identificador);
	}
}
