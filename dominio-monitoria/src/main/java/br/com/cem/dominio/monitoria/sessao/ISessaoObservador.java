package br.com.cem.dominio.monitoria.sessao;

import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;

/** Recebe eventos do ciclo de vida de uma sessão. */
public interface ISessaoObservador {
	default void sessaoRegistrada(Sessao sessao) {}

	default void alunoIncluido(Sessao sessao, UsuarioIdentificador aluno) {}

	default void respostaRecebida(Sessao sessao, RespostaSessao resposta) {}

	default void sessaoRemarcada(Sessao sessao) {}

	default void sessaoCancelada(Sessao sessao) {}
}
