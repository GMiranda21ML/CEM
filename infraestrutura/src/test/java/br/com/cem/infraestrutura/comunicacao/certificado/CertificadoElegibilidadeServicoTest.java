package br.com.cem.infraestrutura.comunicacao.certificado;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.campus.CampusSituacao;
import br.com.cem.dominio.acesso.disciplina.DisciplinaIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioSenha;
import br.com.cem.dominio.acesso.usuario.UsuarioSituacao;
import br.com.cem.dominio.comunicacao.certificado.CertificadoTipo;
import br.com.cem.dominio.comunicacao.certificado.Periodo;
import br.com.cem.infraestrutura.acesso.campus.CampusJpa;
import br.com.cem.infraestrutura.acesso.campus.ICampusRepositorioJpa;
import br.com.cem.infraestrutura.acesso.curso.CursoJpa;
import br.com.cem.infraestrutura.acesso.curso.ICursoRepositorioJpa;
import br.com.cem.infraestrutura.acesso.disciplina.DisciplinaJpa;
import br.com.cem.infraestrutura.acesso.disciplina.IDisciplinaRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.UsuarioJpa;
import br.com.cem.infraestrutura.monitoria.falta.FaltaJpa;
import br.com.cem.infraestrutura.monitoria.falta.IFaltaRepositorioJpa;
import br.com.cem.infraestrutura.monitoria.sessao.ISessaoRepositorioJpa;
import br.com.cem.infraestrutura.monitoria.sessao.SessaoJpa;

@DataJpaTest
class CertificadoElegibilidadeServicoTest {
	private static final LocalDateTime AGORA = LocalDateTime.of(2026, 11, 30, 20, 0);
	private static final Periodo PERIODO = new Periodo(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30));

	@Autowired private IUsuarioRepositorioJpa usuarios;
	@Autowired private ICursoRepositorioJpa cursos;
	@Autowired private IDisciplinaRepositorioJpa disciplinas;
	@Autowired private ICampusRepositorioJpa campus;
	@Autowired private ISessaoRepositorioJpa sessoes;
	@Autowired private IFaltaRepositorioJpa faltas;

	private UsuarioJpa aluno;
	private UsuarioJpa monitor;
	private UsuarioJpa professor;
	private DisciplinaJpa disciplina;
	private CampusJpa campusCentral;
	private CertificadoElegibilidadeServico servico;

	@BeforeEach
	void configurar() {
		aluno = usuario("Ana", "ana@aluno.cem.edu.br", Autorizacao.ALUNO);
		monitor = usuario("Bruno", "bruno@aluno.cem.edu.br", Autorizacao.ALUNO);
		professor = usuario("Clara", "clara@cem.edu.br", Autorizacao.PROFESSOR);
		var curso = cursos.save(new CursoJpa(null, "cem.edu.br", "Computação", "CC"));
		disciplina = disciplinas.save(new DisciplinaJpa(null, "cem.edu.br", curso, professor,
				"Algoritmos", "ALG1001", "Computação"));
		campusCentral = campus.save(new CampusJpa(null, "cem.edu.br", "Campus Central", null,
				CampusSituacao.ATIVO));
		servico = new CertificadoElegibilidadeServico(sessoes, usuarios, disciplinas, () -> AGORA);
	}

	@Test
	void calculaPresencasECargaHorariaDoAlunoIgnorandoFaltaCancelamentoESessaoFutura() {
		sessao(aluno, monitor, AGORA.minusDays(5), 60, false);
		sessao(aluno, monitor, AGORA.minusDays(4), 90, false);
		var comFalta = sessao(aluno, monitor, AGORA.minusDays(3), 120, false);
		falta(comFalta, aluno, "ALUNO");
		sessao(aluno, monitor, AGORA.minusDays(2), 60, true);
		sessao(aluno, monitor, AGORA.plusHours(1), 60, false);

		var evidencia = servico.calcular(identificador(aluno), CertificadoTipo.ALUNO,
				identificador(disciplina), PERIODO);

		assertEquals("Ana", evidencia.beneficiarioNome());
		assertEquals("Algoritmos", evidencia.disciplinaNome());
		assertEquals(2, evidencia.quantidadeSessoes());
		assertEquals(150, evidencia.cargaHorariaMinutos());
	}

	@Test
	void calculaAtuacaoDoMonitorIgnorandoSuaFalta() {
		sessao(aluno, monitor, AGORA.minusDays(3), 60, false);
		var comFalta = sessao(aluno, monitor, AGORA.minusDays(2), 90, false);
		falta(comFalta, monitor, "MONITOR");
		sessao(aluno, monitor, AGORA.minusDays(1), 120, true);

		var evidencia = servico.calcular(identificador(monitor), CertificadoTipo.MONITOR,
				identificador(disciplina), PERIODO);

		assertEquals(1, evidencia.quantidadeSessoes());
		assertEquals(60, evidencia.cargaHorariaMinutos());
	}

	private UsuarioJpa usuario(String nome, String email, Autorizacao papel) {
		return usuarios.save(new UsuarioJpa(null, nome, email, new UsuarioSenha("Cem@2026!").toString(), papel,
				"Computação", null, UsuarioSituacao.ATIVO));
	}

	private SessaoJpa sessao(UsuarioJpa participante, UsuarioJpa responsavel, LocalDateTime inicio, long minutos,
			boolean cancelada) {
		return sessoes.save(new SessaoJpa(null, disciplina, professor, responsavel, campusCentral, "Sala 1",
				List.of(participante), List.of(), inicio, inicio.plusMinutes(minutos), null, cancelada));
	}

	private void falta(SessaoJpa sessao, UsuarioJpa pessoa, String papel) {
		faltas.save(new FaltaJpa(null, sessao, pessoa, papel, professor, null, AGORA, null));
	}

	private static UsuarioIdentificador identificador(UsuarioJpa usuario) {
		return new UsuarioIdentificador(java.util.Objects.requireNonNull(usuario.getIdentificador()).toString());
	}

	private static DisciplinaIdentificador identificador(DisciplinaJpa disciplina) {
		return new DisciplinaIdentificador(java.util.Objects.requireNonNull(disciplina.getIdentificador()).toString());
	}

}
