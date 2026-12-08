package br.com.cem.dominio.comunicacao.notificacao.spi;

import java.util.Collection;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;

/**
 * Chamada pelo subdomínio monitoria quando uma sessão é agendada, remarcada ou cancelada.
 * Usa só tipos neutros (sem referenciar o agregado Sessao) para não criar uma dependência de
 * volta de comunicacao para monitoria.
 */
public interface INotificacaoSessaoServico {
	void notificarAgendamento(String sessaoReferencia, String disciplina, UsuarioIdentificador monitor,
			Collection<UsuarioIdentificador> alunos);

	void notificarAlteracao(String sessaoReferencia, String disciplina, UsuarioIdentificador monitor,
			Collection<UsuarioIdentificador> alunos);

	void notificarCancelamento(String sessaoReferencia, String disciplina, UsuarioIdentificador monitor,
			Collection<UsuarioIdentificador> alunos);

	void notificarResposta(String sessaoReferencia, String disciplina, UsuarioIdentificador monitor, String texto);

	void notificarInclusaoAluno(String sessaoReferencia, String disciplina, UsuarioIdentificador aluno);
}
