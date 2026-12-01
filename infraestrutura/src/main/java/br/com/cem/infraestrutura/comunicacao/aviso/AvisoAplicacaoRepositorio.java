package br.com.cem.infraestrutura.comunicacao.aviso;

import br.com.cem.aplicacao.comunicacao.aviso.AvisoConsulta;
import br.com.cem.aplicacao.comunicacao.aviso.AvisoOrdenacao;
import br.com.cem.aplicacao.comunicacao.aviso.AvisoProjecao;
import br.com.cem.aplicacao.comunicacao.aviso.spi.IAvisoAplicacaoRepositorio;
import br.com.cem.dominio.comunicacao.aviso.AvisoServico;
import br.com.cem.dominio.spi.IRelogioServico;

import dev.sauloaraujo.d5.framework.infraestrutura.AgregadoAplicacaoRepositorioAbstrato;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Objects;
import java.util.Optional;

public class AvisoAplicacaoRepositorio
		extends AgregadoAplicacaoRepositorioAbstrato<AvisoProjecao, AvisoOrdenacao, AvisoConsulta>
		implements IAvisoAplicacaoRepositorio {
	private final IAvisoRepositorioJpa repositorioJpa;
	private final AvisoServico servico;
	private final IRelogioServico relogio;

	public AvisoAplicacaoRepositorio(
			IAvisoRepositorioJpa repositorioJpa,
			AvisoServico servico,
			IRelogioServico relogio) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.servico = Objects.requireNonNull(servico);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	protected Page<AvisoProjecao> pesquisar(AvisoConsulta consulta, Pageable pageable) {
		Objects.requireNonNull(consulta);
		Objects.requireNonNull(pageable);
		boolean podeAlternar = servico.criarAutorizacoes(Optional.empty()).getAlternar();
		return repositorioJpa.pesquisar(
				podeAlternar,
				relogio.agora().toLocalDate(),
				paraLike(consulta.getTexto()),
				pageable);
	}

	@Override
	protected String paraPropriedadeOrdenacao(AvisoOrdenacao ordenacao) {
		return switch (Objects.requireNonNull(ordenacao)) {
			case IDENTIFICADOR -> "identificador";
			case TEXTO -> "titulo";
		};
	}
}
