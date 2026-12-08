package br.com.cem.infraestrutura.comunicacao.notificacao;

import br.com.cem.dominio.comunicacao.notificacao.Notificacao;
import br.com.cem.dominio.comunicacao.notificacao.TipoNotificacao;
import br.com.cem.infraestrutura.acesso.usuario.UsuarioJpa;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.jspecify.annotations.Nullable;

import java.time.LocalDateTime;

@Entity
@Table(name = "NTF_NOTIFICACAO")
public class NotificacaoJpa implements IAgregadoJpa<Notificacao> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "NTF_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "USR_ID")
	@NotNull
	private UsuarioJpa destinatario;

	@Column(name = "NTF_TIPO")
	@Enumerated(EnumType.STRING)
	@NotNull
	private TipoNotificacao tipo;

	@Column(name = "NTF_TITULO")
	@NotNull
	@Size(max = Notificacao.TITULO_TAMANHO)
	private String titulo;

	@Column(name = "NTF_TEXTO")
	@NotNull
	@Size(max = Notificacao.TEXTO_TAMANHO)
	private String texto;

	@Column(name = "NTF_SESSAO_REFERENCIA")
	private @Nullable String sessaoReferencia;

	@Column(name = "NTF_LIDA")
	private boolean lida;

	@Column(name = "NTF_CRIADA_EM")
	@NotNull
	private LocalDateTime criadaEm;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "NTF_REMETENTE_ID")
	private @Nullable UsuarioJpa remetente;

	protected NotificacaoJpa() {}

	public NotificacaoJpa(@Nullable Long identificador, UsuarioJpa destinatario, TipoNotificacao tipo, String titulo,
			String texto, @Nullable String sessaoReferencia, boolean lida, LocalDateTime criadaEm,
			@Nullable UsuarioJpa remetente) {
		this.identificador = identificador;
		this.destinatario = destinatario;
		this.tipo = tipo;
		this.titulo = titulo;
		this.texto = texto;
		this.sessaoReferencia = sessaoReferencia;
		this.lida = lida;
		this.criadaEm = criadaEm;
		this.remetente = remetente;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public UsuarioJpa getDestinatario() {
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

	public @Nullable String getSessaoReferencia() {
		return sessaoReferencia;
	}

	public boolean getLida() {
		return lida;
	}

	public LocalDateTime getCriadaEm() {
		return criadaEm;
	}

	public @Nullable UsuarioJpa getRemetente() {
		return remetente;
	}
}
