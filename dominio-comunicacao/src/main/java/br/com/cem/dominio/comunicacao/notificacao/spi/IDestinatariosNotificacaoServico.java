package br.com.cem.dominio.comunicacao.notificacao.spi;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.comunicacao.notificacao.GrupoDisciplina;

public interface IDestinatariosNotificacaoServico {
	Collection<UsuarioIdentificador> listarAtivosPorPapel(Autorizacao papel);

	/** Grupos de disciplina do remetente (professor ou monitor), com os alunos de cada um. */
	default Collection<GrupoDisciplina> listarGruposDeDisciplina(UsuarioIdentificador remetente) {
		Objects.requireNonNull(remetente);
		return List.of();
	}
}
