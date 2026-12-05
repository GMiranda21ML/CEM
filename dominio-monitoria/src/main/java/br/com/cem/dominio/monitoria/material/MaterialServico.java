package br.com.cem.dominio.monitoria.material;

import java.util.Collection;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.monitoria.material.spi.IMaterialRepositorio;
import br.com.cem.dominio.monitoria.sessao.SessaoIdentificador;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;
import br.com.cem.dominio.spi.IRelogioServico;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.dominio.spi.NaoAutorizadoExcecao;

public final class MaterialServico
		extends AgregadoServicoAbstrato<MaterialIdentificador, Material, AgregadoAutorizacoes<Material>> {
	public static final String IDENTIFICADOR_INEXISTENTE_MODELO = "Não existe material com o identificador %s";
	public static final String IDENTIFICADOR_EXISTENTE_MODELO = "Já existe um material com o identificador %s";
	public static final String SESSAO_CANCELADA_MODELO = "Sessão cancelada não recebe material novo";
	public static final String SESSAO_IMUTAVEL = "A sessão de um material não pode ser alterada";
	public static final String AUTOR_IMUTAVEL = "O autor de um material não pode ser alterado";

	private final IMaterialRepositorio repositorio;
	private final ISessaoRepositorio sessoes;
	private final IUsuarioRepositorio usuarios;
	private final IRelogioServico relogio;

	public MaterialServico(ISegurancaServico segurancaServico, IMaterialRepositorio repositorio,
			ISessaoRepositorio sessoes, IUsuarioRepositorio usuarios, IRelogioServico relogio) {
		super(segurancaServico, repositorio, IDENTIFICADOR_EXISTENTE_MODELO, IDENTIFICADOR_INEXISTENTE_MODELO);

		this.repositorio = Objects.requireNonNull(repositorio);
		this.sessoes = Objects.requireNonNull(sessoes);
		this.usuarios = Objects.requireNonNull(usuarios);
		this.relogio = Objects.requireNonNull(relogio);
	}

	@Override
	public AgregadoAutorizacoes<Material> criarAutorizacoes(Optional<MaterialIdentificador> identificador) {
		Objects.requireNonNull(identificador);

		var existente = identificador.filter(repositorio::existePorIdentificador).map(repositorio::buscarPorIdentificador);
		var gerencia = existente.map(m -> gerenciaSessao(m.getSessao())).orElseGet(this::podeGerenciarAlgumaSessao);

		// Quando não há um material específico (pesquisa por sessão), o acesso de verdade é
		// checado por sessão na camada de aplicação (RN004); aqui só se exige autenticação.
		var buscar = existente.map(m -> gerenciaSessao(m.getSessao()) || participaDaSessao(m.getSessao())).orElse(true);

		return new AgregadoAutorizacoes<>(gerencia, buscar, gerencia, gerencia);
	}

	private boolean podeGerenciarAlgumaSessao() {
		return possuiPapel(Autorizacao.PROFESSOR)
				|| possuiPapel(Autorizacao.ALUNO) && sessoes.existePorMonitor(usuarioAtual());
	}

	private boolean gerenciaSessao(SessaoIdentificador sessao) {
		return sessoes.buscarPorIdentificador(sessao).gerenciadaPor(usuarioAtual());
	}

	private boolean participaDaSessao(SessaoIdentificador sessao) {
		return sessoes.buscarPorIdentificador(sessao).participa(usuarioAtual());
	}

	private boolean possuiPapel(Autorizacao papel) {
		return getSegurancaServico().possuiAutorizacao(papel.name());
	}

	private UsuarioIdentificador usuarioAtual() {
		return usuarios.buscarPorEmail(new UsuarioEmail(getSegurancaServico().getUsuario())).getIdentificador()
				.orElseThrow();
	}

	@Override
	protected void validarInclusao(Material agregado) {
		Objects.requireNonNull(agregado);

		var sessao = sessoes.buscarPorIdentificador(agregado.getSessao());
		Validate.validState(!sessao.getCancelada(), SESSAO_CANCELADA_MODELO);
	}

	@Override
	protected void validarAlteracao(Material agregado) {
		Objects.requireNonNull(agregado);

		var existente = repositorio.buscarPorIdentificador(agregado.getIdentificador().orElseThrow());
		Validate.isTrue(existente.getSessao().equals(agregado.getSessao()), SESSAO_IMUTAVEL);
		Validate.isTrue(existente.getAutor().equals(agregado.getAutor()), AUTOR_IMUTAVEL);
	}

	/** Anexa um material a uma sessão não cancelada; só quem a gerencia pode (RN001/RN002). */
	public Material anexar(SessaoIdentificador sessao, String titulo, String link) {
		Objects.requireNonNull(sessao);

		return incluir(new Material(Optional.empty(), sessao, usuarioAtual(), titulo, new MaterialLink(link),
				relogio.agora()));
	}

	/** Lista os materiais de uma sessão; só quem a gerencia ou participa dela pode ver (RN004). */
	public Collection<Material> listarPorSessao(SessaoIdentificador sessao) {
		Objects.requireNonNull(sessao);

		if (!gerenciaSessao(sessao) && !participaDaSessao(sessao)) {
			throw new NaoAutorizadoExcecao("Ação não autorizada");
		}
		return repositorio.listarPorSessao(sessao);
	}
}
