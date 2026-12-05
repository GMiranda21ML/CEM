package br.com.cem.infraestrutura.monitoria.material;

import br.com.cem.dominio.monitoria.material.Material;
import br.com.cem.dominio.monitoria.material.MaterialLink;
import br.com.cem.infraestrutura.acesso.usuario.UsuarioJpa;
import br.com.cem.infraestrutura.monitoria.sessao.SessaoJpa;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
@Table(name = "MAT_MATERIAL")
public class MaterialJpa implements IAgregadoJpa<Material> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "MAT_ID", updatable = false)
	private @Nullable Long identificador;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "SES_ID")
	@NotNull
	private SessaoJpa sessao;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "USR_ID")
	@NotNull
	private UsuarioJpa autor;

	@Column(name = "MAT_TITULO")
	@NotNull
	@Size(max = Material.TITULO_TAMANHO)
	private String titulo;

	@Column(name = "MAT_LINK", length = MaterialLink.TAMANHO)
	@NotNull
	private String link;

	@Column(name = "MAT_CRIADO_EM")
	@NotNull
	private LocalDateTime criadoEm;

	protected MaterialJpa() {}

	public MaterialJpa(@Nullable Long identificador, SessaoJpa sessao, UsuarioJpa autor, String titulo, String link,
			LocalDateTime criadoEm) {
		this.identificador = identificador;
		this.sessao = sessao;
		this.autor = autor;
		this.titulo = titulo;
		this.link = link;
		this.criadoEm = criadoEm;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public SessaoJpa getSessao() {
		return sessao;
	}

	public UsuarioJpa getAutor() {
		return autor;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getLink() {
		return link;
	}

	public LocalDateTime getCriadoEm() {
		return criadoEm;
	}
}
