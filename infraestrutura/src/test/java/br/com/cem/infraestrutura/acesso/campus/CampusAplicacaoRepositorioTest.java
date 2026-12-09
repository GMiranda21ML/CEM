package br.com.cem.infraestrutura.acesso.campus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import br.com.cem.aplicacao.acesso.campus.CampusConsulta;
import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.campus.Campus;
import br.com.cem.dominio.acesso.campus.CampusSituacao;
import br.com.cem.dominio.acesso.campus.InstituicaoIdentificador;
import br.com.cem.dominio.acesso.campus.spi.IInstituicaoUsuarioServico;
import br.com.cem.dominio.acesso.usuario.Usuario;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.UsuarioSenha;
import br.com.cem.dominio.acesso.usuario.UsuarioSituacao;
import br.com.cem.dominio.monitoria.disponibilidade.Disponibilidade;
import br.com.cem.infraestrutura.DisciplinaTesteFixture;
import br.com.cem.infraestrutura.acesso.disciplina.IDisciplinaRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.UsuarioRepositorio;
import br.com.cem.infraestrutura.monitoria.disponibilidade.DisponibilidadeRepositorio;
import br.com.cem.infraestrutura.monitoria.disponibilidade.IDisponibilidadeRepositorioJpa;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

@DataJpaTest
class CampusAplicacaoRepositorioTest {
	@Autowired
	private ICampusRepositorioJpa repositorioJpa;
	@Autowired
	private IDisponibilidadeRepositorioJpa disponibilidadeRepositorioJpa;
	@Autowired
	private IUsuarioRepositorioJpa usuarioRepositorioJpa;
	@Autowired
	private IDisciplinaRepositorioJpa disciplinaRepositorioJpa;
	@Autowired
	private DisciplinaTesteFixture disciplinaTesteFixture;

	private CampusRepositorio repositorio;
	private CampusAplicacaoRepositorio aplicacaoRepositorio;

	@BeforeEach
	void configurar() {
		var segurancaServico = mock(ISegurancaServico.class);
		var instituicaoServico = mock(IInstituicaoUsuarioServico.class);
		when(segurancaServico.getUsuario()).thenReturn("coordenador@cem.edu.br");
		when(instituicaoServico.buscarPorUsuario("coordenador@cem.edu.br"))
				.thenReturn(new InstituicaoIdentificador("cem.edu.br"));
		repositorio = new CampusRepositorio(repositorioJpa);
		aplicacaoRepositorio = new CampusAplicacaoRepositorio(repositorioJpa, segurancaServico, instituicaoServico);
	}

	@Test
	void pesquisaSomenteCampiDaInstituicao() {
		repositorio.incluir(new Campus(Optional.empty(), new InstituicaoIdentificador("cem.edu.br"), "Centro", null,
				CampusSituacao.ATIVO));
		repositorio.incluir(new Campus(Optional.empty(), new InstituicaoIdentificador("outra.edu.br"), "Centro", null,
				CampusSituacao.ATIVO));
		var consulta = new CampusConsulta(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.of("cent"), Optional.of(CampusSituacao.ATIVO));

		var resultado = aplicacaoRepositorio.pesquisar(consulta);

		assertEquals(1, resultado.getTotal());
		assertEquals(new InstituicaoIdentificador("cem.edu.br"),
				resultado.getProjecoes().getFirst().getInstituicao());
	}

	@Test
	void informaQuantidadeDeHorariosDeDisponibilidadePorCampus() {
		var campus = repositorio.incluir(new Campus(Optional.empty(), new InstituicaoIdentificador("cem.edu.br"),
				"Centro", null, CampusSituacao.ATIVO));
		var usuarios = new UsuarioRepositorio(usuarioRepositorioJpa);
		var professor = incluirUsuario(usuarios, "Professor", Autorizacao.PROFESSOR);
		var monitor = incluirUsuario(usuarios, "Monitor", Autorizacao.ALUNO);
		disciplinaTesteFixture.incluir("Cálculo I", professor.getIdentificador().orElseThrow());
		var disponibilidades = new DisponibilidadeRepositorio(disponibilidadeRepositorioJpa, usuarioRepositorioJpa,
				repositorioJpa, disciplinaRepositorioJpa);
		disponibilidades.incluir(new Disponibilidade(Optional.empty(), "Cálculo I",
				monitor.getIdentificador().orElseThrow(), campus.getIdentificador().orElseThrow(), 1,
				LocalTime.of(10, 0), LocalTime.of(12, 0)));
		var consulta = new CampusConsulta(Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(),
				Optional.empty(), Optional.empty());

		var resultado = aplicacaoRepositorio.pesquisar(consulta);

		assertEquals(1, resultado.getTotal());
		assertEquals(1, resultado.getProjecoes().getFirst().getQuantidadeHorariosDisponibilidade());
	}

	private static Usuario incluirUsuario(UsuarioRepositorio repositorioUsuarios, String nome, Autorizacao papel) {
		return repositorioUsuarios.incluir(new Usuario(Optional.empty(), nome,
				new UsuarioEmail(nome.toLowerCase() + "@cem.edu.br"), new UsuarioSenha("Cem@2026!"), papel, null, null,
				UsuarioSituacao.ATIVO));
	}
}
