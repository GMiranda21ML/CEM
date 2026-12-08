package br.com.cem.ui.backend.monitoria.sessao;

import java.util.Objects;
import java.util.Optional;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cem.aplicacao.monitoria.sessao.ContextoAgenda;
import br.com.cem.aplicacao.monitoria.sessao.SessaoAplicacaoServico;
import br.com.cem.aplicacao.monitoria.sessao.SessaoConsulta;
import br.com.cem.aplicacao.monitoria.sessao.SessaoProjecao;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.campus.CampusIdentificador;
import br.com.cem.dominio.monitoria.sessao.RespostaSessao;
import br.com.cem.dominio.monitoria.sessao.Sessao;
import br.com.cem.dominio.monitoria.sessao.SessaoAutorizacoes;
import br.com.cem.dominio.monitoria.sessao.SessaoIdentificador;
import br.com.cem.dominio.monitoria.sessao.SessaoServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "monitoria/sessao")
public class SessaoControlador
		extends AgregadoControladorAbstrato<
				SessaoIdentificador, Sessao, SessaoAutorizacoes, SessaoProjecao, SessaoConsulta> {
	private final SessaoServico servico;
	private final SessaoAplicacaoServico aplicacao;

	public SessaoControlador(SessaoServico servico, SessaoAplicacaoServico aplicacao) {
		super(servico, aplicacao);
		this.servico = Objects.requireNonNull(servico);
		this.aplicacao = Objects.requireNonNull(aplicacao);
	}

	@GetMapping("contexto")
	public ContextoAgenda contexto() {
		return aplicacao.contexto();
	}

	@PostMapping("registrar")
	public Sessao registrar(@RequestBody Sessao sessao) {
		return servico.registrar(sessao);
	}

	@PostMapping("{identificador}/adicionar-aluno")
	public Sessao adicionarAluno(
			@PathVariable SessaoIdentificador identificador, @RequestBody AlunoSessaoRequisicao requisicao) {
		return servico.adicionarAluno(identificador, new UsuarioIdentificador(requisicao.aluno()));
	}

	@PostMapping("{identificador}/remover-aluno")
	public Sessao removerAluno(@PathVariable SessaoIdentificador identificador, @RequestBody AlunoSessaoRequisicao requisicao) {
		return servico.removerAluno(identificador, new UsuarioIdentificador(requisicao.aluno()));
	}

	@PostMapping("{identificador}/alterar-dados")
	public Sessao alterarDados(@PathVariable SessaoIdentificador identificador, @RequestBody AlterarDadosSessaoRequisicao requisicao) {
		return servico.alterarDados(identificador, new CampusIdentificador(requisicao.campus()), requisicao.sala());
	}

	@PostMapping("{identificador}/responder")
	public Sessao responder(
			@PathVariable SessaoIdentificador identificador,
			@RequestBody RespostaSessaoRequisicao requisicao) {
		return servico.responder(
				identificador,
				new RespostaSessao(
						new UsuarioIdentificador(requisicao.aluno()),
						requisicao.situacao(),
						Optional.ofNullable(requisicao.motivo()),
						Optional.ofNullable(requisicao.inicioSugerido())));
	}

	@PostMapping("{identificador}/remarcar-sugestao")
	public Sessao remarcarSugestao(
			@PathVariable SessaoIdentificador identificador,
			@RequestBody AlunoSessaoRequisicao requisicao) {
		return servico.remarcarParaSugestao(
				identificador, new UsuarioIdentificador(requisicao.aluno()));
	}

	@PostMapping("{identificador}/remarcar")
	public Sessao remarcar(
			@PathVariable SessaoIdentificador identificador,
			@RequestBody RemarcarSessaoRequisicao requisicao) {
		Objects.requireNonNull(requisicao);
		return servico.remarcar(identificador, requisicao.inicio(), requisicao.fim());
	}

	@PostMapping("{identificador}/cancelar")
	public void cancelar(@PathVariable SessaoIdentificador identificador) {
		servico.cancelar(identificador);
	}
}
