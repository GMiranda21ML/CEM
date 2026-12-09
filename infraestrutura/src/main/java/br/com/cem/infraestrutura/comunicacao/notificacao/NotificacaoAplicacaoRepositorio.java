package br.com.cem.infraestrutura.comunicacao.notificacao;

import br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoConsulta;
import br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoOrdenacao;
import br.com.cem.aplicacao.comunicacao.notificacao.NotificacaoProjecao;
import br.com.cem.aplicacao.comunicacao.notificacao.spi.INotificacaoAplicacaoRepositorio;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class NotificacaoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<NotificacaoProjecao, NotificacaoOrdenacao, NotificacaoConsulta>
		implements INotificacaoAplicacaoRepositorio {
	private final INotificacaoRepositorioJpa repositorioJpa;
	private final ISegurancaServico seguranca;
	private final IUsuarioRepositorio usuarios;

	public NotificacaoAplicacaoRepositorio(INotificacaoRepositorioJpa repositorioJpa, ISegurancaServico seguranca,
			IUsuarioRepositorio usuarios) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.seguranca = Objects.requireNonNull(seguranca);
		this.usuarios = Objects.requireNonNull(usuarios);
	}

	@Override
	protected Page<NotificacaoProjecao> pesquisar(NotificacaoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		// A pesquisa é sempre restrita ao próprio usuário autenticado: ninguém pesquisa a
		// notificação de outra pessoa por aqui.
		var eu = usuarios.buscarPorEmail(new UsuarioEmail(seguranca.getUsuario())).getIdentificador().orElseThrow();
		if (consulta.getEnviadasPorMim().orElse(false)) {
			return repositorioJpa.pesquisarEnviadasPorMim(Long.valueOf(eu.toString()), pageable);
		}
		boolean apenasNaoLidas = consulta.getApenasNaoLidas().orElse(false);
		return repositorioJpa.pesquisar(Long.valueOf(eu.toString()), apenasNaoLidas, pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(NotificacaoOrdenacao ordenacao) {
		return switch (Objects.requireNonNull(ordenacao)) {
			case CRIADA_EM -> "criadaEm";
		};
	}
}
