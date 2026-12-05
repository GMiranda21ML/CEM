package br.com.cem.infraestrutura.monitoria.material;

import br.com.cem.aplicacao.monitoria.material.MaterialConsulta;
import br.com.cem.aplicacao.monitoria.material.MaterialOrdenacao;
import br.com.cem.aplicacao.monitoria.material.MaterialProjecao;
import br.com.cem.aplicacao.monitoria.material.spi.IMaterialAplicacaoRepositorio;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.monitoria.sessao.SessaoIdentificador;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;
import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Objects;

public class MaterialAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<MaterialProjecao, MaterialOrdenacao, MaterialConsulta>
		implements IMaterialAplicacaoRepositorio {
	private final IMaterialRepositorioJpa repositorioJpa;
	private final ISessaoRepositorio sessoes;
	private final IUsuarioRepositorio usuarios;
	private final ISegurancaServico seguranca;

	public MaterialAplicacaoRepositorio(IMaterialRepositorioJpa repositorioJpa, ISessaoRepositorio sessoes,
			IUsuarioRepositorio usuarios, ISegurancaServico seguranca) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.sessoes = Objects.requireNonNull(sessoes);
		this.usuarios = Objects.requireNonNull(usuarios);
		this.seguranca = Objects.requireNonNull(seguranca);
	}

	@Override
	protected Page<MaterialProjecao> pesquisar(MaterialConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);

		var sessaoId = new SessaoIdentificador(
				consulta.getSessao().orElseThrow(() -> new IllegalArgumentException("Informe a sessão")));
		var sessao = sessoes.buscarPorIdentificador(sessaoId);
		var eu = usuarios.buscarPorEmail(new UsuarioEmail(seguranca.getUsuario())).getIdentificador().orElseThrow();

		if (!sessao.gerenciadaPor(eu) && !sessao.participa(eu)) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}

		return repositorioJpa.pesquisar(Long.valueOf(sessaoId.toString()), pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(MaterialOrdenacao ordenacao) {
		return switch (Objects.requireNonNull(ordenacao)) {
			case CRIADO_EM -> "criadoEm";
		};
	}
}
