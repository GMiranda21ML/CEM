package br.com.cem.infraestrutura.comunicacao.notificacao;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioSituacao;
import br.com.cem.dominio.comunicacao.notificacao.spi.IDestinatariosNotificacaoServico;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Component
public final class DestinatariosNotificacaoServico implements IDestinatariosNotificacaoServico {
	private final IUsuarioRepositorioJpa usuarios;

	public DestinatariosNotificacaoServico(IUsuarioRepositorioJpa usuarios) {
		this.usuarios = Objects.requireNonNull(usuarios);
	}

	@Override
	public Collection<UsuarioIdentificador> listarAtivosPorPapel(Autorizacao papel) {
		Objects.requireNonNull(papel);
		List<UsuarioIdentificador> resultado = new ArrayList<>();
		for (var usuario : usuarios.findByPapelAndSituacao(papel, UsuarioSituacao.ATIVO)) {
			resultado.add(new UsuarioIdentificador(Objects.requireNonNull(usuario.getIdentificador()).toString()));
		}
		return resultado;
	}
}
