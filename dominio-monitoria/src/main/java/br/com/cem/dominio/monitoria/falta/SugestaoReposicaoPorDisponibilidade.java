package br.com.cem.dominio.monitoria.falta;

import br.com.cem.dominio.acesso.campus.spi.ICampusRepositorio;
import br.com.cem.dominio.monitoria.disponibilidade.Disponibilidade;
import br.com.cem.dominio.monitoria.disponibilidade.spi.IDisponibilidadeRepositorio;
import br.com.cem.dominio.monitoria.sessao.Sessao;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;
import br.com.cem.dominio.spi.IRelogioServico;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Estratégia que preserva a seleção de horários pela disponibilidade do monitor. */
public final class SugestaoReposicaoPorDisponibilidade implements IEstrategiaSugestaoReposicao {
	private final ISessaoRepositorio sessoes;
	private final IDisponibilidadeRepositorio disponibilidades;
	private final ICampusRepositorio campusRepositorio;
	private final IRelogioServico relogio;

	public SugestaoReposicaoPorDisponibilidade(
			ISessaoRepositorio sessoes,
			IDisponibilidadeRepositorio disponibilidades,
			ICampusRepositorio campusRepositorio,
			IRelogioServico relogio) {
		this.sessoes = Objects.requireNonNull(sessoes);
		this.disponibilidades = Objects.requireNonNull(disponibilidades);
		this.campusRepositorio = Objects.requireNonNull(campusRepositorio);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public List<SugestaoReposicao> sugerir(Falta falta, Sessao sessao) {
		Objects.requireNonNull(falta);
		Objects.requireNonNull(sessao);
		var duracao = Duration.between(sessao.getInicio(), sessao.getFim());
		var alunos = falta.deAluno() ? List.of(falta.getPessoa()) : sessao.getAlunos();
		var resultado = new ArrayList<SugestaoReposicao>();
		var disponiveis =
				disponibilidades.buscarDoMonitor(sessao.getMonitor(), sessao.getDisciplina()).stream()
						.sorted(
								Comparator.comparing(Disponibilidade::getInicio)
										.thenComparing(d -> d.getCampus().toString()))
						.toList();
		for (int dia = 1;
				dia <= FaltaServico.PRAZO_SUGESTOES_DIAS && resultado.size() < FaltaServico.QUANTIDADE_SUGESTOES;
				dia++) {
			var data = relogio.agora().toLocalDate().plusDays(dia);
			for (var d : disponiveis) {
				if (resultado.size() == FaltaServico.QUANTIDADE_SUGESTOES) break;
				var inicio = data.atTime(d.getInicio());
				var fim = inicio.plus(duracao);
				if (data.getDayOfWeek().getValue() == d.getDiaSemana()
						&& !fim.isAfter(data.atTime(d.getFim()))
						&& campusRepositorio.buscarPorIdentificador(d.getCampus()).estaAtivo()
						&& alunos.stream().noneMatch(
								aluno -> sessoes.conflita(sessao.getMonitor(), aluno, inicio, fim))) {
					var sugestao = new SugestaoReposicao(inicio, fim, d.getCampus());
					if (!resultado.contains(sugestao)) resultado.add(sugestao);
				}
			}
		}
		return List.copyOf(resultado);
	}
}
