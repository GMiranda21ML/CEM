package br.com.cem.dominio.monitoria.material;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.monitoria.sessao.SessaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Material implements IAgregado<MaterialIdentificador> {
	public static final int TITULO_TAMANHO = 120;

	private final Optional<MaterialIdentificador> identificador;
	private final SessaoIdentificador sessao;
	private final UsuarioIdentificador autor;
	private final String titulo;
	private final MaterialLink link;
	private final LocalDateTime criadoEm;

	public Material(Optional<MaterialIdentificador> identificador, SessaoIdentificador sessao,
			UsuarioIdentificador autor, String titulo, MaterialLink link, LocalDateTime criadoEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.sessao = Objects.requireNonNull(sessao);
		this.autor = Objects.requireNonNull(autor);

		this.titulo = Validate.notBlank(titulo, "Título do material em branco");
		Validate.isTrue(titulo.length() <= TITULO_TAMANHO, "Título maior que %d caracteres", TITULO_TAMANHO);

		this.link = Objects.requireNonNull(link);
		this.criadoEm = Objects.requireNonNull(criadoEm);
	}

	@Override
	public Optional<MaterialIdentificador> getIdentificador() {
		return identificador;
	}

	public SessaoIdentificador getSessao() {
		return sessao;
	}

	public UsuarioIdentificador getAutor() {
		return autor;
	}

	public String getTitulo() {
		return titulo;
	}

	public MaterialLink getLink() {
		return link;
	}

	public LocalDateTime getCriadoEm() {
		return criadoEm;
	}

	public Material editar(String novoTitulo, MaterialLink novoLink) {
		return new Material(identificador, sessao, autor, novoTitulo, novoLink, criadoEm);
	}
}
