package br.com.cem.dominio.monitoria.candidatura.spi;

import br.com.cem.dominio.acesso.disciplina.DisciplinaIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.monitoria.candidatura.Candidatura;
import br.com.cem.dominio.monitoria.candidatura.CandidaturaIdentificador;
import br.com.cem.dominio.monitoria.selecao.SelecaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

import java.util.Collection;

public interface ICandidaturaRepositorio
		extends IAgregadoRepositorio<CandidaturaIdentificador, Candidatura> {
	boolean existePorSelecao(SelecaoIdentificador selecao);

	boolean existeAtivaPorAlunoEDisciplina(
			UsuarioIdentificador aluno, DisciplinaIdentificador disciplina);

	long contarMonitoriasAtivasNoSemestre(
			UsuarioIdentificador aluno, String semestre, DisciplinaIdentificador disciplinaIgnorada);

	/** Indica se o aluno tem candidatura aprovada na disciplina no semestre informado (RN004 da F006). */
	boolean ehMonitorAtivo(
			UsuarioIdentificador aluno, DisciplinaIdentificador disciplina, String semestre);

	/** Indica se o aluno tem alguma candidatura aprovada no semestre informado. */
	boolean ehMonitorEmAlgumaDisciplina(UsuarioIdentificador aluno, String semestre);

	Collection<Candidatura> listarPorSelecao(SelecaoIdentificador selecao);
}
