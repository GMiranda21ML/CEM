package br.com.cem.infraestrutura.monitoria.material;

import static org.junit.jupiter.api.Assertions.*;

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
import br.com.cem.dominio.monitoria.material.Material;
import br.com.cem.dominio.monitoria.material.MaterialIdentificador;
import br.com.cem.dominio.monitoria.material.MaterialLink;
import br.com.cem.dominio.monitoria.sessao.Sessao;
import br.com.cem.dominio.monitoria.sessao.SessaoIdentificador;
import br.com.cem.infraestrutura.DisciplinaTesteFixture;
import br.com.cem.infraestrutura.acesso.campus.CampusRepositorio;
import br.com.cem.infraestrutura.acesso.campus.ICampusRepositorioJpa;
import br.com.cem.infraestrutura.acesso.disciplina.IDisciplinaRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.UsuarioRepositorio;
import br.com.cem.infraestrutura.monitoria.sessao.ISessaoRepositorioJpa;
import br.com.cem.infraestrutura.monitoria.sessao.SessaoRepositorio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@DataJpaTest
class MaterialRepositorioTest {
	private final LocalDateTime agora = LocalDateTime.of(2026, 12, 5, 9, 0);

	@Autowired private IMaterialRepositorioJpa jpa;
	@Autowired private ISessaoRepositorioJpa sessoesJpa;
	@Autowired private IUsuarioRepositorioJpa usuariosJpa;
	@Autowired private ICampusRepositorioJpa campusJpa;
	@Autowired private IDisciplinaRepositorioJpa disciplinasJpa;
	@Autowired private DisciplinaTesteFixture disciplinasFixture;

	private UsuarioIdentificador monitor;
	private SessaoIdentificador sessao;

	@BeforeEach
	void configurar() {
		var usuarios = new UsuarioRepositorio(usuariosJpa);
		monitor = usuario(usuarios, "Monitor", Autorizacao.ALUNO);
		var aluno = usuario(usuarios, "Aluno", Autorizacao.ALUNO);
		var professor = usuario(usuarios, "Professor", Autorizacao.PROFESSOR);
		var campus = new CampusRepositorio(campusJpa)
				.incluir(new Campus(Optional.empty(), new InstituicaoIdentificador("cem.edu.br"), "Central", null,
						CampusSituacao.ATIVO))
				.getIdentificador().orElseThrow();
		disciplinasFixture.incluir("Cálculo I", professor);
		var repositorioSessao = new SessaoRepositorio(sessoesJpa, usuariosJpa, campusJpa, disciplinasJpa);
		sessao = repositorioSessao
				.incluir(new Sessao(Optional.empty(), "Cálculo I", professor, monitor, campus, List.of(aluno),
						agora.plusDays(1), agora.plusDays(1).plusHours(1), false))
				.getIdentificador().orElseThrow();
	}

	private UsuarioIdentificador usuario(UsuarioRepositorio repo, String nome, Autorizacao papel) {
		return repo.incluir(new Usuario(Optional.empty(), nome, new UsuarioEmail(nome.toLowerCase() + "@cem.edu.br"),
				new UsuarioSenha("Cem@2026!"), papel, null, null, UsuarioSituacao.ATIVO)).getIdentificador()
				.orElseThrow();
	}

	private MaterialRepositorio repositorio() {
		return new MaterialRepositorio(jpa, sessoesJpa, usuariosJpa);
	}

	@Test
	void persisteEBusca() {
		var repo = repositorio();
		var material = repo.incluir(new Material(Optional.empty(), sessao, monitor, "Slides da aula",
				new MaterialLink("https://drive.google.com/slides"), agora));
		var id = material.getIdentificador().orElseThrow();

		assertTrue(repo.existePorIdentificador(id));
		assertEquals("Slides da aula", repo.buscarPorIdentificador(id).getTitulo());
		assertFalse(repo.existePorIdentificador(new MaterialIdentificador("999999")));
	}

	@Test
	void alteraEExclui() {
		var repo = repositorio();
		var material = repo.incluir(new Material(Optional.empty(), sessao, monitor, "Slides da aula",
				new MaterialLink("https://drive.google.com/slides"), agora));

		repo.alterar(material.editar("Slides atualizados", new MaterialLink("https://drive.google.com/novo")));
		var atualizado = repo.buscarPorIdentificador(material.getIdentificador().orElseThrow());
		assertEquals("Slides atualizados", atualizado.getTitulo());

		repo.excluir(material.getIdentificador().orElseThrow());
		assertFalse(repo.existePorIdentificador(material.getIdentificador().orElseThrow()));
	}

	@Test
	void listaPorSessao() {
		var repo = repositorio();
		repo.incluir(new Material(Optional.empty(), sessao, monitor, "Material 1",
				new MaterialLink("https://drive.google.com/1"), agora));
		repo.incluir(new Material(Optional.empty(), sessao, monitor, "Material 2",
				new MaterialLink("https://drive.google.com/2"), agora));

		var lista = repo.listarPorSessao(sessao);
		assertEquals(2, lista.size());
	}
}
