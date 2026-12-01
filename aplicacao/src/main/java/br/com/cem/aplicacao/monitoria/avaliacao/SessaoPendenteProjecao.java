package br.com.cem.aplicacao.monitoria.avaliacao;

import java.time.LocalDateTime;
import java.util.Objects;

import br.com.cem.dominio.monitoria.avaliacao.AvaliacaoPerfil;
import br.com.cem.dominio.monitoria.avaliacao.SessaoIdentificador;

public final class SessaoPendenteProjecao {
	private final SessaoIdentificador sessao;
	private final LocalDateTime realizadaEm;
	private final AvaliacaoPerfil perfil;
	private final String disciplina;

	public SessaoPendenteProjecao(Long sessao, LocalDateTime realizadaEm, boolean monitor, String disciplina) {
		this.sessao = new SessaoIdentificador(Objects.requireNonNull(sessao).toString());
		this.realizadaEm = Objects.requireNonNull(realizadaEm);
		this.perfil = monitor ? AvaliacaoPerfil.MONITOR : AvaliacaoPerfil.ALUNO;
		this.disciplina = Objects.requireNonNull(disciplina);
	}

	public String getDisciplina() {
		return disciplina;
	}

	public SessaoIdentificador getSessao() {
		return sessao;
	}

	public LocalDateTime getRealizadaEm() {
		return realizadaEm;
	}

	public AvaliacaoPerfil getPerfil() {
		return perfil;
	}
}
