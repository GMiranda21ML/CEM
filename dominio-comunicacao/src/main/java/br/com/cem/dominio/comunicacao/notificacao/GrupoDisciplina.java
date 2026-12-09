package br.com.cem.dominio.comunicacao.notificacao;

import java.util.Collection;
import java.util.Objects;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;

/** Alunos das sessões de uma disciplina do remetente (professor ou monitor), para envio manual. */
public final class GrupoDisciplina {
	private final String disciplina;
	private final Collection<UsuarioIdentificador> alunos;

	public GrupoDisciplina(String disciplina, Collection<UsuarioIdentificador> alunos) {
		this.disciplina = Objects.requireNonNull(disciplina);
		this.alunos = Objects.requireNonNull(alunos);
	}

	public String getDisciplina() {
		return disciplina;
	}

	public Collection<UsuarioIdentificador> getAlunos() {
		return alunos;
	}
}
