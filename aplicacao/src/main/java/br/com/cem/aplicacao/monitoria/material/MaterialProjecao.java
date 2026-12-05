package br.com.cem.aplicacao.monitoria.material;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.cem.dominio.monitoria.material.Material;
import br.com.cem.dominio.monitoria.material.MaterialIdentificador;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;

public final class MaterialProjecao implements IProjecao<Material> {
	private final MaterialIdentificador identificador;
	private final String titulo;
	private final String link;
	private final String autorNome;
	private final LocalDateTime criadoEm;

	public MaterialProjecao(MaterialIdentificador identificador, String titulo, String link, String autorNome,
			LocalDateTime criadoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.titulo = Objects.requireNonNull(titulo);
		this.link = Objects.requireNonNull(link);
		this.autorNome = Objects.requireNonNull(autorNome);
		this.criadoEm = Objects.requireNonNull(criadoEm);
	}

	public MaterialProjecao(Long identificador, String titulo, String link, String autorNome,
			LocalDateTime criadoEm) {
		this(new MaterialIdentificador(identificador.toString()), titulo, link, autorNome, criadoEm);
	}

	public MaterialIdentificador getIdentificador() {
		return identificador;
	}

	public String getTitulo() {
		return titulo;
	}

	public String getLink() {
		return link;
	}

	public String getAutorNome() {
		return autorNome;
	}

	public LocalDateTime getCriadoEm() {
		return criadoEm;
	}
}
