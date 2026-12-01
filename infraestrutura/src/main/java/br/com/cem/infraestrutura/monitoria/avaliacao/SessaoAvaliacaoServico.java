package br.com.cem.infraestrutura.monitoria.avaliacao;

import java.util.Objects;

import org.springframework.stereotype.Component;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.monitoria.avaliacao.AvaliacaoPerfil;
import br.com.cem.dominio.monitoria.avaliacao.SessaoAvaliavel;
import br.com.cem.dominio.monitoria.avaliacao.SessaoIdentificador;
import br.com.cem.dominio.monitoria.avaliacao.spi.ISessaoAvaliacaoServico;
import br.com.cem.dominio.monitoria.falta.spi.IFaltaRepositorio;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;
import br.com.cem.dominio.spi.IRelogioServico;

@Component
public final class SessaoAvaliacaoServico implements ISessaoAvaliacaoServico {
	private final ISessaoRepositorio sessoes;
	private final IFaltaRepositorio faltas;
	private final IRelogioServico relogio;

	public SessaoAvaliacaoServico(ISessaoRepositorio sessoes, IFaltaRepositorio faltas, IRelogioServico relogio) {
		this.sessoes = Objects.requireNonNull(sessoes);
		this.faltas = Objects.requireNonNull(faltas);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public SessaoAvaliavel buscarParaAvaliacao(
			SessaoIdentificador sessao, UsuarioIdentificador participante) {
		Objects.requireNonNull(sessao);
		Objects.requireNonNull(participante);
		var identificador =
				new br.com.cem.dominio.monitoria.sessao.SessaoIdentificador(sessao.toString());
		var encontrada = sessoes.buscarPorIdentificador(identificador);
		var idPersistido = encontrada.getIdentificador().orElseThrow();
		var monitor = encontrada.getMonitor().equals(participante);
		var realizada = encontrada.realizada(relogio.agora())
				&& !faltas.existePorSessaoEPessoa(idPersistido, encontrada.getMonitor());
		var participou = monitor || (encontrada.getAlunos().contains(participante)
				&& !faltas.existePorSessaoEPessoa(idPersistido, participante));
		return new SessaoAvaliavel(
				new SessaoIdentificador(idPersistido.toString()),
				realizada,
				encontrada.getFim(),
				participou,
				monitor ? AvaliacaoPerfil.MONITOR : AvaliacaoPerfil.ALUNO);
	}
}
