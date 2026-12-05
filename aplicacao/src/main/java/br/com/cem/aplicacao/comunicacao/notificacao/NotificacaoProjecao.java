package br.com.cem.aplicacao.comunicacao.notificacao;

import java.time.LocalDateTime;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import br.com.cem.dominio.comunicacao.notificacao.Notificacao;
import br.com.cem.dominio.comunicacao.notificacao.NotificacaoIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.TipoNotificacao;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class NotificacaoProjecao implements IProjecao<Notificacao> {
	private final NotificacaoIdentificador identificador;
	private final TipoNotificacao tipo;
	private final String titulo;
	private final String texto;
	private final @Nullable String sessaoReferencia;
	private final boolean lida;
	private final LocalDateTime criadaEm;

	public NotificacaoProjecao(NotificacaoIdentificador identificador, TipoNotificacao tipo, String titulo,
			String texto, @Nullable String sessaoReferencia, boolean lida, LocalDateTime criadaEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.tipo = Objects.requireNonNull(tipo);
		this.titulo = Objects.requireNonNull(titulo);
		this.texto = Objects.requireNonNull(texto);
		this.sessaoReferencia = sessaoReferencia;
		this.lida = lida;
		this.criadaEm = Objects.requireNonNull(criadaEm);
	}

	public NotificacaoProjecao(Long identificador, TipoNotificacao tipo, String titulo, String texto,
			@Nullable String sessaoReferencia, boolean lida, LocalDateTime criadaEm) {
		this(new NotificacaoIdentificador(identificador.toString()), tipo, titulo, texto, sessaoReferencia, lida,
				criadaEm);
	}

	public NotificacaoIdentificador getIdentificador() {
		return identificador;
	}

	public TipoNotificacao getTipo() {
		return tipo;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getTexto() {
		return texto;
	}

	public @Nullable String getSessaoReferencia() {
		return sessaoReferencia;
	}

	public boolean getLida() {
		return lida;
	}

	public LocalDateTime getCriadaEm() {
		return criadaEm;
	}
}
