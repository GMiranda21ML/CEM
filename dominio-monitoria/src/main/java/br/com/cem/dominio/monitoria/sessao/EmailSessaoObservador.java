package br.com.cem.dominio.monitoria.sessao;

import br.com.cem.dominio.acesso.usuario.Usuario;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.spi.IEnviadorEmailServico;

import java.util.Objects;

/** Observador que envia aos alunos os e-mails já previstos no fluxo de sessões. */
public final class EmailSessaoObservador implements ISessaoObservador {
	private static final String ASSUNTO = "Sessão de monitoria atualizada";
	private final IEnviadorEmailServico enviadorEmail;
	private final IUsuarioRepositorio usuarios;

	public EmailSessaoObservador(IEnviadorEmailServico enviadorEmail, IUsuarioRepositorio usuarios) {
		this.enviadorEmail = Objects.requireNonNull(enviadorEmail);
		this.usuarios = Objects.requireNonNull(usuarios);
	}

	@Override
	public void sessaoRegistrada(Sessao sessao) {
		notificarParticipantes(sessao, "Uma sessão foi marcada para você.");
	}

	@Override
	public void alunoIncluido(Sessao sessao, UsuarioIdentificador aluno) {
		notificar(usuarios.buscarPorIdentificador(Objects.requireNonNull(aluno)), sessao,
				"Você foi incluído em uma sessão de monitoria.");
	}

	@Override
	public void sessaoRemarcada(Sessao sessao) {
		notificarParticipantes(sessao, "O horário da sessão foi remarcado.");
	}

	private void notificarParticipantes(Sessao sessao, String mensagem) {
		Objects.requireNonNull(sessao);
		for (UsuarioIdentificador aluno : sessao.getAlunos()) {
			notificar(usuarios.buscarPorIdentificador(aluno), sessao, mensagem);
		}
	}

	private void notificar(Usuario usuario, Sessao sessao, String mensagem) {
		Objects.requireNonNull(usuario);
		Objects.requireNonNull(sessao);
		try {
			enviadorEmail.enviar(
					usuario.getEmailInstitucional().toString(),
						ASSUNTO,
						"Disciplina: " + sessao.getDisciplina()
								+ "\nInício: " + sessao.getInicio()
								+ "\nFim: " + sessao.getFim()
								+ "\n" + mensagem);
		} catch (RuntimeException falhaDeEmail) {
			// Uma falha de e-mail não desfaz o registro ou a atualização da sessão.
		}
	}
}
