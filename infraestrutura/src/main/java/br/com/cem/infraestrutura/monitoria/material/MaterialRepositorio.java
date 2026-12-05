package br.com.cem.infraestrutura.monitoria.material;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.monitoria.material.Material;
import br.com.cem.dominio.monitoria.material.MaterialIdentificador;
import br.com.cem.dominio.monitoria.material.MaterialLink;
import br.com.cem.dominio.monitoria.material.MaterialServico;
import br.com.cem.dominio.monitoria.material.spi.IMaterialRepositorio;
import br.com.cem.dominio.monitoria.sessao.SessaoIdentificador;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;
import br.com.cem.infraestrutura.monitoria.sessao.ISessaoRepositorioJpa;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoRepositorioAbstrato;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class MaterialRepositorio
		extends AgregadoRepositorioAbstrato<MaterialIdentificador, Material, Long, MaterialJpa>
		implements IMaterialRepositorio {
	private final IMaterialRepositorioJpa repositorioJpa;
	private final ISessaoRepositorioJpa sessaoRepositorioJpa;
	private final IUsuarioRepositorioJpa usuarioRepositorioJpa;

	public MaterialRepositorio(IMaterialRepositorioJpa repositorioJpa, ISessaoRepositorioJpa sessaoRepositorioJpa,
			IUsuarioRepositorioJpa usuarioRepositorioJpa) {
		super(repositorioJpa, MaterialServico.IDENTIFICADOR_INEXISTENTE_MODELO);
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.sessaoRepositorioJpa = Objects.requireNonNull(sessaoRepositorioJpa);
		this.usuarioRepositorioJpa = Objects.requireNonNull(usuarioRepositorioJpa);
	}

	@Override
	protected MaterialJpa paraJpa(Material a) {
		Objects.requireNonNull(a);
		return new MaterialJpa(
				a.getIdentificador().map(this::paraIdentificadorJpa).orElse(null),
				sessaoRepositorioJpa.getReferenceById(Long.valueOf(a.getSessao().toString())),
				usuarioRepositorioJpa.getReferenceById(Long.valueOf(a.getAutor().toString())),
				a.getTitulo(),
				a.getLink().toString(),
				a.getCriadoEm());
	}

	@Override
	protected Material paraAgregado(MaterialJpa a) {
		Objects.requireNonNull(a);
		return new Material(
				Optional.of(new MaterialIdentificador(Objects.requireNonNull(a.getIdentificador()).toString())),
				new SessaoIdentificador(Objects.requireNonNull(a.getSessao().getIdentificador()).toString()),
				new UsuarioIdentificador(Objects.requireNonNull(a.getAutor().getIdentificador()).toString()),
				a.getTitulo(),
				new MaterialLink(a.getLink()),
				a.getCriadoEm());
	}

	@Override
	protected Long paraIdentificadorJpa(MaterialIdentificador id) {
		Objects.requireNonNull(id);
		try {
			return Long.valueOf(id.toString());
		} catch (NumberFormatException ex) {
			throw new AgregadoInexistenteExcecao(MaterialServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(id));
		}
	}

	@Override
	public boolean existePorIdentificador(MaterialIdentificador id) {
		Objects.requireNonNull(id);
		try {
			return super.existePorIdentificador(id);
		} catch (AgregadoInexistenteExcecao ex) {
			return false;
		}
	}

	@Override
	public Collection<Material> listarPorSessao(SessaoIdentificador sessao) {
		Objects.requireNonNull(sessao);
		List<Material> resultado = new ArrayList<>();
		for (var jpa : repositorioJpa.listarPorSessao(Long.valueOf(sessao.toString()))) {
			resultado.add(paraAgregado(jpa));
		}
		return resultado;
	}
}
