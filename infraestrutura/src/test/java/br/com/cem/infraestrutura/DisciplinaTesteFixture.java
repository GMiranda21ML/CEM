package br.com.cem.infraestrutura;

import java.util.Objects;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.infraestrutura.acesso.curso.CursoJpa;
import br.com.cem.infraestrutura.acesso.curso.ICursoRepositorioJpa;
import br.com.cem.infraestrutura.acesso.disciplina.DisciplinaJpa;
import br.com.cem.infraestrutura.acesso.disciplina.IDisciplinaRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;

public final class DisciplinaTesteFixture {
	private final ICursoRepositorioJpa cursos;
	private final IDisciplinaRepositorioJpa disciplinas;
	private final IUsuarioRepositorioJpa usuarios;

	public DisciplinaTesteFixture(ICursoRepositorioJpa cursos, IDisciplinaRepositorioJpa disciplinas,
			IUsuarioRepositorioJpa usuarios) {
		this.cursos = Objects.requireNonNull(cursos);
		this.disciplinas = Objects.requireNonNull(disciplinas);
		this.usuarios = Objects.requireNonNull(usuarios);
	}

	public void incluir(String nome, UsuarioIdentificador professor) {
		Objects.requireNonNull(nome);
		Objects.requireNonNull(professor);
		if (disciplinas.findByNomeIgnoreCaseOrCodigoIgnoreCase(nome, nome).isPresent()) {
			return;
		}
		var curso = cursos.findAll().stream()
				.filter(c -> c.getNome().equals("Curso das sessões"))
				.findFirst()
				.orElseGet(() -> cursos.save(new CursoJpa(null, "cem.edu.br", "Curso das sessões", "SES")));
		var professorJpa = usuarios.findById(Long.valueOf(professor.toString())).orElseThrow();
		var codigo = "TST%04d".formatted(disciplinas.count() + 1);
		disciplinas.save(new DisciplinaJpa(null, "cem.edu.br", curso, professorJpa, nome, codigo, "Testes"));
	}
}
