package br.com.cem.infraestrutura.monitoria.avaliacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoAplicacaoServico;
import br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoConsulta;
import br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoOrdenacao;
import br.com.cem.aplicacao.monitoria.avaliacao.SessaoPendenteProjecao;
import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.campus.Campus;
import br.com.cem.dominio.acesso.campus.CampusIdentificador;
import br.com.cem.dominio.acesso.campus.CampusSituacao;
import br.com.cem.dominio.acesso.campus.InstituicaoIdentificador;
import br.com.cem.dominio.acesso.usuario.Usuario;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioSenha;
import br.com.cem.dominio.acesso.usuario.UsuarioSituacao;
import br.com.cem.dominio.monitoria.avaliacao.AvaliacaoPerfil;
import br.com.cem.dominio.monitoria.avaliacao.AvaliacaoServico;
import br.com.cem.dominio.monitoria.avaliacao.SessaoIdentificador;
import br.com.cem.dominio.monitoria.falta.Falta;
import br.com.cem.dominio.monitoria.sessao.Sessao;
import br.com.cem.dominio.spi.IRelogioServico;
import br.com.cem.infraestrutura.DisciplinaTesteFixture;
import br.com.cem.infraestrutura.acesso.campus.CampusRepositorio;
import br.com.cem.infraestrutura.acesso.campus.ICampusRepositorioJpa;
import br.com.cem.infraestrutura.acesso.disciplina.IDisciplinaRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.UsuarioRepositorio;
import br.com.cem.infraestrutura.monitoria.falta.FaltaRepositorio;
import br.com.cem.infraestrutura.monitoria.falta.IFaltaRepositorioJpa;
import br.com.cem.infraestrutura.monitoria.sessao.ISessaoRepositorioJpa;
import br.com.cem.infraestrutura.monitoria.sessao.SessaoRepositorio;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

@DataJpaTest
class AvaliacaoIntegracaoTest {
	private final LocalDateTime agora = LocalDateTime.of(2026, 11, 30, 14, 0);

	@Autowired private IAvaliacaoRepositorioJpa avaliacoesJpa;
	@Autowired private ISessaoRepositorioJpa sessoesJpa;
	@Autowired private IFaltaRepositorioJpa faltasJpa;
	@Autowired private IUsuarioRepositorioJpa usuariosJpa;
	@Autowired private ICampusRepositorioJpa campusJpa;
	@Autowired private IDisciplinaRepositorioJpa disciplinasJpa;
	@Autowired private DisciplinaTesteFixture disciplinasFixture;

	private SessaoRepositorio sessoes;
	private FaltaRepositorio faltas;
	private AvaliacaoServico servico;
	private AvaliacaoAplicacaoServico aplicacao;
	private ISegurancaServico seguranca;
	private CampusIdentificador campus;
	private UsuarioIdentificador aluno;
	private UsuarioIdentificador monitor;
	private UsuarioIdentificador professor;

	@BeforeEach
	void configurar() {
		var usuarios = new UsuarioRepositorio(usuariosJpa);
		aluno = incluirUsuario(usuarios, "Aluno", Autorizacao.ALUNO);
		monitor = incluirUsuario(usuarios, "Monitor", Autorizacao.ALUNO);
		professor = incluirUsuario(usuarios, "Professor", Autorizacao.PROFESSOR);
		campus = new CampusRepositorio(campusJpa).incluir(new Campus(Optional.empty(),
				new InstituicaoIdentificador("cem.edu.br"), "Central", null, CampusSituacao.ATIVO))
				.getIdentificador().orElseThrow();
		disciplinasFixture.incluir("Cálculo I", professor);
		sessoes = new SessaoRepositorio(sessoesJpa, usuariosJpa, campusJpa, disciplinasJpa);
		faltas = new FaltaRepositorio(faltasJpa, sessoesJpa, usuariosJpa);
		var relogio = mock(IRelogioServico.class);
		when(relogio.agora()).thenReturn(agora);
		seguranca = mock(ISegurancaServico.class);
		when(seguranca.possuiAutorizacao(Autorizacao.ALUNO.name())).thenReturn(true);
		when(seguranca.getUsuario()).thenReturn("aluno@cem.edu.br");
		servico = new AvaliacaoServico(seguranca, new AvaliacaoRepositorio(avaliacoesJpa, usuariosJpa),
				new SessaoAvaliacaoServico(sessoes, faltas, relogio), usuarios, relogio);
		aplicacao = new AvaliacaoAplicacaoServico(new AvaliacaoAplicacaoRepositorio(avaliacoesJpa, seguranca, usuarios),
				new SessaoPendenteAplicacaoRepositorio(avaliacoesJpa, relogio), servico, seguranca, usuarios);
	}

	@Test
	void consultaPendenciasComPrazoInclusivoEFaltasReais() {
		var noLimite = incluirSessao(agora.minusDays(7), false, List.of(aluno));
		incluirSessao(agora.minusDays(7).minusMinutes(1), false, List.of(aluno));
		incluirSessao(agora.plusHours(2), false, List.of(aluno));
		incluirSessao(agora.minusHours(3), true, List.of(aluno));
		var outroAluno = incluirUsuario(new UsuarioRepositorio(usuariosJpa), "Visitante", Autorizacao.ALUNO);
		incluirSessao(agora.minusHours(4), false, List.of(outroAluno));
		var faltaAluno = incluirSessao(agora.minusDays(1), false, List.of(aluno));
		var faltaMonitor = incluirSessao(agora.minusDays(2), false, List.of(aluno));
		registrarFalta(faltaAluno, aluno, "ALUNO", monitor);
		registrarFalta(faltaMonitor, monitor, "MONITOR", aluno);

		assertEquals(List.of(noLimite),
				aplicacao.pesquisarPendentes().stream().map(SessaoPendenteProjecao::getSessao).toList());
		assertEquals(AvaliacaoServico.SEM_PARTICIPACAO,
				assertThrows(IllegalStateException.class, () -> servico.registrar(faltaAluno, 5, null)).getMessage());
		assertEquals(AvaliacaoServico.SESSAO_NAO_REALIZADA,
				assertThrows(IllegalStateException.class, () -> servico.registrar(faltaMonitor, 5, null)).getMessage());
	}

	@Test
	void alunoEMonitorAvaliamEMonitorEditaSemConfundirAutoria() {
		var sessao = incluirSessao(agora.minusHours(2), false, List.of(aluno));
		var consulta = new AvaliacaoConsulta(Optional.of(AvaliacaoOrdenacao.REGISTRADA_EM), Optional.of(true),
				Optional.empty(), Optional.empty(), Optional.empty());
		var doAluno = servico.registrar(new SessaoIdentificador("0" + sessao), 5, null);
		assertEquals(sessao, doAluno.getSessao());
		var painelAluno = aplicacao.pesquisarPainel(consulta);
		assertEquals(List.of(), painelAluno.pendentes());
		assertEquals("Cálculo I", painelAluno.avaliadas().getProjecoes().getFirst().getDisciplina().orElseThrow());

		when(seguranca.getUsuario()).thenReturn("monitor@cem.edu.br");
		assertEquals(AvaliacaoPerfil.MONITOR, aplicacao.pesquisarPendentes().getFirst().getPerfil());
		var doMonitor = servico.registrar(sessao, 3, null);
		servico.editar(doMonitor.getIdentificador().orElseThrow(), 4, "Atualizado");
		var resultado = aplicacao.pesquisarDaSessao(sessao, consulta);
		assertEquals(2, resultado.getAvaliacoes().getTotal());
		assertEquals(4.5, resultado.getMedia());
		assertEquals("Atualizado", resultado.getMinhaAvaliacao().orElseThrow().getComentario());
		assertEquals(doAluno.getIdentificador().orElseThrow(), painelAluno.avaliadas().getProjecoes().getFirst()
				.getIdentificador());
	}

	private UsuarioIdentificador incluirUsuario(UsuarioRepositorio repositorio, String nome, Autorizacao papel) {
		return repositorio.incluir(new Usuario(Optional.empty(), nome,
				new UsuarioEmail(nome.toLowerCase(java.util.Locale.ROOT) + "@cem.edu.br"),
				new UsuarioSenha("Cem@2026!"), papel, null, null, UsuarioSituacao.ATIVO)).getIdentificador().orElseThrow();
	}

	private SessaoIdentificador incluirSessao(LocalDateTime fim, boolean cancelada, List<UsuarioIdentificador> alunos) {
		var sessao = sessoes.incluir(new Sessao(Optional.empty(), "Cálculo I", professor, monitor, campus, alunos,
				fim.minusHours(1), fim, cancelada));
		return new SessaoIdentificador(sessao.getIdentificador().orElseThrow().toString());
	}

	private void registrarFalta(SessaoIdentificador sessao, UsuarioIdentificador pessoa, String papel,
			UsuarioIdentificador autor) {
		faltas.incluir(new Falta(Optional.empty(),
				new br.com.cem.dominio.monitoria.sessao.SessaoIdentificador(sessao.toString()), pessoa, papel, autor,
				Optional.empty(), agora, Optional.empty()));
	}
}
