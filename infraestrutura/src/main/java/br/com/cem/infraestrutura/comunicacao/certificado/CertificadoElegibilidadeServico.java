package br.com.cem.infraestrutura.comunicacao.certificado;

import java.time.Duration;
import java.util.Objects;

import org.springframework.stereotype.Component;

import br.com.cem.dominio.acesso.disciplina.DisciplinaIdentificador;
import br.com.cem.dominio.acesso.disciplina.DisciplinaServico;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioServico;
import br.com.cem.dominio.comunicacao.certificado.CertificadoTipo;
import br.com.cem.dominio.comunicacao.certificado.EvidenciaCertificacao;
import br.com.cem.dominio.comunicacao.certificado.Periodo;
import br.com.cem.dominio.comunicacao.certificado.spi.ICertificadoElegibilidadeServico;
import br.com.cem.dominio.spi.IRelogioServico;
import br.com.cem.infraestrutura.acesso.disciplina.IDisciplinaRepositorioJpa;
import br.com.cem.infraestrutura.acesso.usuario.IUsuarioRepositorioJpa;
import br.com.cem.infraestrutura.monitoria.sessao.ISessaoRepositorioJpa;
import br.com.cem.infraestrutura.monitoria.sessao.SessaoJpa;

import dev.sauloaraujo.d5.framework.dominio.AgregadoInexistenteExcecao;

@Component
public final class CertificadoElegibilidadeServico implements ICertificadoElegibilidadeServico {
	private final ISessaoRepositorioJpa sessaoRepositorio;
	private final IUsuarioRepositorioJpa usuarioRepositorio;
	private final IDisciplinaRepositorioJpa disciplinaRepositorio;
	private final IRelogioServico relogioServico;

	public CertificadoElegibilidadeServico(ISessaoRepositorioJpa sessaoRepositorio,
			IUsuarioRepositorioJpa usuarioRepositorio, IDisciplinaRepositorioJpa disciplinaRepositorio,
			IRelogioServico relogioServico) {
		this.sessaoRepositorio = Objects.requireNonNull(sessaoRepositorio);
		this.usuarioRepositorio = Objects.requireNonNull(usuarioRepositorio);
		this.disciplinaRepositorio = Objects.requireNonNull(disciplinaRepositorio);
		this.relogioServico = Objects.requireNonNull(relogioServico);
	}

	@Override
	public EvidenciaCertificacao calcular(UsuarioIdentificador beneficiario, CertificadoTipo tipo,
			DisciplinaIdentificador disciplina, Periodo periodo) {
		Objects.requireNonNull(beneficiario);
		Objects.requireNonNull(tipo);
		Objects.requireNonNull(disciplina);
		Objects.requireNonNull(periodo);

		var beneficiarioJpa = usuarioRepositorio.findById(identificadorUsuario(beneficiario))
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(beneficiario)));
		var disciplinaJpa = disciplinaRepositorio.findById(identificadorDisciplina(disciplina))
				.orElseThrow(() -> new AgregadoInexistenteExcecao(
						DisciplinaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(disciplina)));
		var inicio = periodo.getInicio().atStartOfDay();
		var fimExclusivo = periodo.getFim().plusDays(1).atStartOfDay();
		var agora = relogioServico.agora();
		var beneficiarioJpaIdentificador = Objects.requireNonNull(beneficiarioJpa.getIdentificador());
		var disciplinaJpaIdentificador = Objects.requireNonNull(disciplinaJpa.getIdentificador());
		var sessoes = tipo == CertificadoTipo.ALUNO
				? sessaoRepositorio.listarValidasParaCertificadoDeAluno(beneficiarioJpaIdentificador,
						disciplinaJpaIdentificador, inicio, fimExclusivo, agora)
				: sessaoRepositorio.listarValidasParaCertificadoDeMonitor(beneficiarioJpaIdentificador,
						disciplinaJpaIdentificador, inicio, fimExclusivo, agora);
		var minutos = sessoes.stream()
				.mapToLong(CertificadoElegibilidadeServico::duracaoEmMinutos)
				.reduce(0L, Math::addExact);

		return new EvidenciaCertificacao(beneficiarioJpa.getNome(), disciplinaJpa.getNome(), sessoes.size(), minutos);
	}

	private static long duracaoEmMinutos(SessaoJpa sessao) {
		Objects.requireNonNull(sessao);
		return Duration.between(sessao.getInicio(), sessao.getFim()).toMinutes();
	}

	private static Long identificadorUsuario(UsuarioIdentificador identificador) {
		try {
			return Long.valueOf(identificador.toString());
		} catch (NumberFormatException excecao) {
			throw new AgregadoInexistenteExcecao(
					UsuarioServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
		}
	}

	private static Long identificadorDisciplina(DisciplinaIdentificador identificador) {
		try {
			return Long.valueOf(identificador.toString());
		} catch (NumberFormatException excecao) {
			throw new AgregadoInexistenteExcecao(
					DisciplinaServico.IDENTIFICADOR_INEXISTENTE_MODELO.formatted(identificador));
		}
	}
}
