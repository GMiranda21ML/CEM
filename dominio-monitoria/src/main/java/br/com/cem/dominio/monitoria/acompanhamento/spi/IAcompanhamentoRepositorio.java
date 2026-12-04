package br.com.cem.dominio.monitoria.acompanhamento.spi;

import br.com.cem.dominio.acesso.disciplina.DisciplinaIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.monitoria.acompanhamento.Acompanhamento;
import br.com.cem.dominio.monitoria.acompanhamento.AcompanhamentoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IAcompanhamentoRepositorio
		extends IAgregadoRepositorio<AcompanhamentoIdentificador, Acompanhamento> {
	boolean existeAtivoPorAlunoEDisciplina(
			UsuarioIdentificador aluno, DisciplinaIdentificador disciplina);

	boolean existeEncerradoPorAlunoEDisciplina(
			UsuarioIdentificador aluno, DisciplinaIdentificador disciplina);

	/**
	 * Indica se o aluno tem acompanhamento encerrado na disciplina e nenhum acompanhamento ativo
	 * nela. Um novo acompanhamento ativo volta a aceitar feedbacks (RN001 e RN002 da F013).
	 */
	boolean existeBloqueioPorEncerramento(
			UsuarioIdentificador aluno,
			String disciplinaNomeOuCodigo,
			UsuarioIdentificador professor);
}
