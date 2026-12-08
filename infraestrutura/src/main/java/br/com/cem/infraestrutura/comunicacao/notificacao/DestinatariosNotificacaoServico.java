package br.com.cem.infraestrutura.comunicacao.notificacao;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.disciplina.spi.IDisciplinaRepositorio;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioSituacao;
import br.com.cem.dominio.comunicacao.notificacao.GrupoDisciplina;
import br.com.cem.dominio.comunicacao.notificacao.spi.IDestinatariosNotificacaoServico;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Component
public final class DestinatariosNotificacaoServico implements IDestinatariosNotificacaoServico {
	private final IUsuarioRepositorioJpa usuarios;
	private final IDisciplinaRepositorio disciplinas;
	private final ISessaoRepositorio sessoes;

	public DestinatariosNotificacaoServico(IUsuarioRepositorioJpa usuarios, IDisciplinaRepositorio disciplinas,
			ISessaoRepositorio sessoes) {
		this.usuarios = Objects.requireNonNull(usuarios);
		this.disciplinas = Objects.requireNonNull(disciplinas);
		this.sessoes = Objects.requireNonNull(sessoes);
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

	@Override
	public Collection<GrupoDisciplina> listarGruposDeDisciplina(UsuarioIdentificador remetente) {
		Objects.requireNonNull(remetente);
		List<GrupoDisciplina> grupos = new ArrayList<>();

		for (var disciplina : disciplinas.listarPorProfessor(remetente)) {
			Set<UsuarioIdentificador> alunos = new LinkedHashSet<>();
			for (var sessao : sessoes.listarPorDisciplina(disciplina.getNome())) {
				alunos.addAll(sessao.getAlunos());
			}
			if (!alunos.isEmpty()) {
				grupos.add(new GrupoDisciplina(disciplina.getNome(), alunos));
			}
		}

		Map<String, Set<UsuarioIdentificador>> alunosPorDisciplinaDoMonitor = new LinkedHashMap<>();
		for (var sessao : sessoes.listarPorMonitor(remetente)) {
			var alunos = alunosPorDisciplinaDoMonitor.computeIfAbsent(sessao.getDisciplina(), d -> new LinkedHashSet<>());
			alunos.addAll(sessao.getAlunos());
		}
		for (var entrada : alunosPorDisciplinaDoMonitor.entrySet()) {
			grupos.add(new GrupoDisciplina(entrada.getKey(), entrada.getValue()));
		}

		return grupos;
	}
}
