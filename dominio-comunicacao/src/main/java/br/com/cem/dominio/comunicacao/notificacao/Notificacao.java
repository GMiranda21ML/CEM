package br.com.cem.dominio.comunicacao.notificacao;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Notificacao implements IAgregado<NotificacaoIdentificador> {
	public static final int TITULO_TAMANHO = 80;
	public static final int TEXTO_TAMANHO = 500;

	private final Optional<NotificacaoIdentificador> identificador;
	private final UsuarioIdentificador destinatario;
	private final TipoNotificacao tipo;
	private final String titulo;
	private final String texto;
	private final Optional<String> sessaoReferencia;
	private final boolean lida;
	private final LocalDateTime criadaEm;
	private final Optional<UsuarioIdentificador> remetente;

	public Notificacao(Optional<NotificacaoIdentificador> identificador, UsuarioIdentificador destinatario,
			TipoNotificacao tipo, String titulo, String texto, Optional<String> sessaoReferencia, boolean lida,
			LocalDateTime criadaEm) {
		this(identificador, destinatario, tipo, titulo, texto, sessaoReferencia, lida, criadaEm, Optional.empty());
	}

	public Notificacao(Optional<NotificacaoIdentificador> identificador, UsuarioIdentificador destinatario,
			TipoNotificacao tipo, String titulo, String texto, Optional<String> sessaoReferencia, boolean lida,
			LocalDateTime criadaEm, Optional<UsuarioIdentificador> remetente) {
		this.identificador = Objects.requireNonNull(identificador);
		this.destinatario = Objects.requireNonNull(destinatario);
		this.tipo = Objects.requireNonNull(tipo);

		this.titulo = Validate.notBlank(titulo, "Título da notificação em branco");
		Validate.isTrue(titulo.length() <= TITULO_TAMANHO, "Título maior que %d caracteres", TITULO_TAMANHO);

		this.texto = Validate.notBlank(texto, "Texto da notificação em branco");
		Validate.isTrue(texto.length() <= TEXTO_TAMANHO, "Texto maior que %d caracteres", TEXTO_TAMANHO);

		this.sessaoReferencia = Objects.requireNonNull(sessaoReferencia);
		this.lida = lida;
		this.criadaEm = Objects.requireNonNull(criadaEm);
		this.remetente = Objects.requireNonNull(remetente);
	}

	@Override
	public Optional<NotificacaoIdentificador> getIdentificador() {
		return identificador;
	}

	public UsuarioIdentificador getDestinatario() {
		return destinatario;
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

	public Optional<String> getSessaoReferencia() {
		return sessaoReferencia;
	}

	public boolean getLida() {
		return lida;
	}

	public LocalDateTime getCriadaEm() {
		return criadaEm;
	}

	public Optional<UsuarioIdentificador> getRemetente() {
		return remetente;
	}

	public Notificacao marcarComoLida() {
		Validate.validState(!lida, "Notificação já está lida");
		return new Notificacao(identificador, destinatario, tipo, titulo, texto, sessaoReferencia, true, criadaEm,
				remetente);
	}
}
