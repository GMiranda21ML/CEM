package br.com.cem.infraestrutura.monitoria.avaliacao;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import br.com.cem.aplicacao.monitoria.avaliacao.SessaoPendenteProjecao;
import br.com.cem.aplicacao.monitoria.avaliacao.spi.ISessaoPendenteAplicacaoRepositorio;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.monitoria.avaliacao.AvaliacaoServico;
import br.com.cem.dominio.spi.IRelogioServico;

@Component
public final class SessaoPendenteAplicacaoRepositorio implements ISessaoPendenteAplicacaoRepositorio {
	private final IAvaliacaoRepositorioJpa repositorioJpa;
	private final IRelogioServico relogio;

	public SessaoPendenteAplicacaoRepositorio(IAvaliacaoRepositorioJpa repositorioJpa, IRelogioServico relogio) {
		this.repositorioJpa = Objects.requireNonNull(repositorioJpa);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public List<SessaoPendenteProjecao> pesquisar(UsuarioIdentificador participante) {
		Objects.requireNonNull(participante);
		var agora = relogio.agora();
		return repositorioJpa.pesquisarPendentes(
				Long.valueOf(participante.toString()), agora.minusDays(AvaliacaoServico.PRAZO_DIAS), agora);
	}
}
