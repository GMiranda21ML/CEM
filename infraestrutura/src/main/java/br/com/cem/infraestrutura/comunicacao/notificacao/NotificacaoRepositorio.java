package br.com.cem.infraestrutura.comunicacao.notificacao;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.Notificacao;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoServico;
import br.com.cem.dominio.comunicacao.notificacao.TipoNotificacao;
import br.com.cem.dominio.comunicacao.notificacao.spi.INotificacaoRepositorio;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.stereotype.Component;

@Component
public class NotificacaoRepositorio
		extends AgregadoRepositorioAbstrato<NotificacaoIdentificador, Notificacao, Long, NotificacaoJpa>
		implements INotificacaoRepositorio {
	private final INotificacaoRepositorioJpa repositorioJpa;
	private final IUsuarioRepositorioJpa usuarioRepositorioJpa;

	public NotificacaoRepositorio(INotificacaoRepositorioJpa repositorioJpa,
			IUsuarioRepositorioJpa usuarioRepositorioJpa) {
		super(repositorioJpa, NotificacaoServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.usuarioRepositorioJpa = Objects.requireNonNull(usuarioRepositorioJpa);
	}

	@Override
	protected NotificacaoJpa paraJpa(Notificacao a) {
		Objects.requireNonNull(a);
		var remetenteJpa = a.getRemetente()
				.map(remetente -> usuarioRepositorioJpa.getReferenceById(Long.valueOf(remetente.toString())))
				.orElse(null);
		return new NotificacaoJpa(
				a.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				usuarioRepositorioJpa.getReferenceById(Long.valueOf(a.getDestinatario().toString())),
				a.getTipo(),
				a.getTitulo(),
				a.getTexto(),
				a.getSessaoReferencia().orElse(null),
				a.getLida(),
				a.getCriadaEm(),
				remetenteJpa);
	}

	@Override
	protected Notificacao paraAgregado(NotificacaoJpa a) {
		Objects.requireNonNull(a);
		var remetente = Optional.ofNullable(a.getRemetente())
				.map(r -> new UsuarioIdentificador(Objects.requireNonNull(r.getIdentificador()).toString()));
		return new Notificacao(
				Optional.of(new NotificacaoIdentificador(Objects.requireNonNull(a.getIdentificador()).toString())),
				new UsuarioIdentificador(Objects.requireNonNull(a.getDestinatario().getIdentificador()).toString()),
				a.getTipo(),
				a.getTitulo(),
				a.getTexto(),
				Optional.ofNullable(a.getSessaoReferencia()),
				a.getLida(),
				a.getCriadaEm(),
				remetente);
	}

	@Override
	protected Long paraIdentificadorJpa(NotificacaoIdentificador id) {
		Objects.requireNonNull(id);
		try {
			return Long.valueOf(id.toString());
		} catch (NumberFormatException ex) {
			throw new AgregadoInexistenteExcecao(NotificacaoServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
		}
	}

	@Override
	public boolean existePorIdentificador(NotificacaoIdentificador id) {
		Objects.requireNonNull(id);
		try {
			return super.existePorIdentificador(id);
		} catch (AgregadoInexistenteExcecao ex) {
			return false;
		}
	}

	@Override
	public boolean existeParaSessao(String sessaoReferencia, TipoNotificacao tipo) {
		Objects.requireNonNull(sessaoReferencia);
		Objects.requireNonNull(tipo);
		return repositorioJpa.existeParaSessao(sessaoReferencia, tipo);
	}

	@Override
	public Collection<Notificacao> listarPorDestinatario(UsuarioIdentificador destinatario, boolean apenasNaoLidas) {
		Objects.requireNonNull(destinatario);
		List<Notificacao> resultado = new ArrayList<>();
		for (var jpa : repositorioJpa.listarPorDestinatario(Long.valueOf(destinatario.toString()), apenasNaoLidas)) {
			resultado.add(paraAgregado(jpa));
		}
		return resultado;
	}
}
