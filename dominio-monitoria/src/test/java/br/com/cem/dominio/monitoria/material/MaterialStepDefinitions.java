package br.com.cem.dominio.monitoria.material;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import br.com.cem.dominio.Autorizacao;
import br.com.cem.dominio.acesso.campus.CampusIdentificador;
import br.com.cem.dominio.acesso.usuario.Usuario;
import br.com.cem.dominio.acesso.usuario.UsuarioEmail;
import br.com.cem.dominio.acesso.usuario.UsuarioIdentificador;
import br.com.cem.dominio.acesso.usuario.UsuarioSenha;
import br.com.cem.dominio.acesso.usuario.UsuarioSituacao;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.monitoria.material.spi.IMaterialRepositorio;
import br.com.cem.dominio.monitoria.sessao.Sessao;
import br.com.cem.dominio.monitoria.sessao.SessaoIdentificador;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;
import br.com.cem.dominio.spi.IRelogioServico;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

import io.cucumber.java.pt.Dado;
import io.cucumber.java.pt.Então;
import io.cucumber.java.pt.Quando;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public final class MaterialStepDefinitions {
	private static final UsuarioIdentificador MONITOR = new UsuarioIdentificador("1");
	private static final UsuarioIdentificador PROFESSOR = new UsuarioIdentificador("2");
	private static final UsuarioIdentificador ALUNO = new UsuarioIdentificador("3");
	private static final UsuarioIdentificador ESTRANHO = new UsuarioIdentificador("4");
	private static final CampusIdentificador CAMPUS = new CampusIdentificador("1");
	private static final SessaoIdentificador SESSAO = new SessaoIdentificador("1");
	private static final MaterialIdentificador MATERIAL_ID = new MaterialIdentificador("10");
	private static final LocalDateTime AGORA = LocalDateTime.of(2026, 12, 5, 9, 0);

	private final ISegurancaServico seguranca = mock(ISegurancaServico.class);
	private final IMaterialRepositorio repositorio = mock(IMaterialRepositorio.class);
	private final ISessaoRepositorio sessoes = mock(ISessaoRepositorio.class);
	private final IUsuarioRepositorio usuarios = mock(IUsuarioRepositorio.class);
	private final IRelogioServico relogio = mock(IRelogioServico.class);
	private final MaterialServico servico = new MaterialServico(seguranca, repositorio, sessoes, usuarios, relogio);

	private RuntimeException excecaoCapturada;
	private Material materialCriado;
	private Material materialAtual;
	private Collection<Material> resultado;

	public MaterialStepDefinitions() {
		when(relogio.agora()).thenReturn(AGORA);
		when(repositorio.incluir(any())).thenAnswer(chamada -> chamada.getArgument(0));
	}

	@Dado("uma sessão não cancelada com monitor, professor e um aluno participante")
	public void preparar_sessao_ativa() {
		prepararSessao(false);
	}

	@Dado("uma sessão cancelada com monitor, professor e um aluno participante")
	public void preparar_sessao_cancelada() {
		prepararSessao(true);
	}

	private void prepararSessao(boolean cancelada) {
		var sessao = new Sessao(Optional.of(SESSAO), "Cálculo I", PROFESSOR, MONITOR, CAMPUS, List.of(ALUNO),
				AGORA.plusDays(1), AGORA.plusDays(1).plusHours(1), cancelada);
		when(sessoes.existePorIdentificador(SESSAO)).thenReturn(true);
		when(sessoes.buscarPorIdentificador(SESSAO)).thenReturn(sessao);
	}

	@Quando("{string} anexa um material com o título {string} e o link {string}")
	public void anexar_como(String papel, String titulo, String link) {
		autenticarComo(papel);
		materialCriado = servico.anexar(SESSAO, titulo, link);
	}

	@Então("o material é anexado à sessão")
	public void verificar_anexado() {
		assertEquals(SESSAO, materialCriado.getSessao());
		verify(repositorio).incluir(any());
	}

	@Quando("o aluno participante tenta anexar um material")
	public void aluno_tenta_anexar() {
		autenticarComo("aluno participante");
		capturar(() -> servico.anexar(SESSAO, "Título", "https://drive.google.com/x"));
	}

	@Quando("o monitor tenta anexar um material nessa sessão")
	public void monitor_tenta_anexar_cancelada() {
		autenticarComo("monitor");
		capturar(() -> servico.anexar(SESSAO, "Título", "https://drive.google.com/x"));
	}

	@Quando("o monitor tenta anexar um material com o link {string}")
	public void monitor_tenta_link_invalido(String link) {
		autenticarComo("monitor");
		capturar(() -> servico.anexar(SESSAO, "Título", link));
	}

	@Quando("o monitor tenta anexar um material com o título vazio")
	public void monitor_tenta_titulo_vazio() {
		autenticarComo("monitor");
		capturar(() -> servico.anexar(SESSAO, "", "https://drive.google.com/x"));
	}

	@Dado("um material anexado por {string} a uma sessão não cancelada")
	public void preparar_material_existente(String papel) {
		prepararSessao(false);
		var autor = identificadorDoPapel(papel);
		materialAtual = new Material(Optional.of(MATERIAL_ID), SESSAO, autor, "Slides da aula",
				new MaterialLink("https://drive.google.com/slides"), AGORA);
		when(repositorio.existePorIdentificador(MATERIAL_ID)).thenReturn(true);
		when(repositorio.buscarPorIdentificador(MATERIAL_ID)).thenAnswer(chamada -> materialAtual);
		doAnswer(chamada -> {
			materialAtual = chamada.getArgument(0);
			return null;
		}).when(repositorio).alterar(any());
	}

	@Quando("{string} edita o material para o título {string} e o link {string}")
	public void editar_como(String papel, String titulo, String link) {
		autenticarComo(papel);
		servico.alterar(materialAtual.editar(titulo, new MaterialLink(link)));
	}

	@Então("o material é atualizado preservando a sessão e o autor")
	public void verificar_atualizado() {
		assertEquals("Slides atualizados", materialAtual.getTitulo());
		assertEquals(SESSAO, materialAtual.getSessao());
		verify(repositorio).alterar(any());
	}

	@Quando("o aluno participante tenta editar o material")
	public void aluno_tenta_editar() {
		autenticarComo("aluno participante");
		capturar(() -> servico
				.alterar(materialAtual.editar("Outro título", new MaterialLink("https://drive.google.com/outro"))));
	}

	@Quando("{string} remove o material")
	public void remover_como(String papel) {
		autenticarComo(papel);
		servico.excluir(MATERIAL_ID);
	}

	@Então("o material é removido")
	public void verificar_removido() {
		verify(repositorio).excluir(MATERIAL_ID);
	}

	@Quando("o aluno participante tenta remover o material")
	public void aluno_tenta_remover() {
		autenticarComo("aluno participante");
		capturar(() -> servico.excluir(MATERIAL_ID));
	}

	@Quando("o aluno participante consulta os materiais dessa sessão")
	public void aluno_consulta_materiais() {
		autenticarComo("aluno participante");
		when(repositorio.listarPorSessao(SESSAO)).thenReturn(List.of(materialAtual));
		resultado = servico.listarPorSessao(SESSAO);
	}

	@Então("o material aparece no resultado")
	public void verificar_material_no_resultado() {
		assertEquals(1, resultado.size());
		assertTrue(resultado.contains(materialAtual));
	}

	@Quando("uma pessoa estranha à sessão tenta consultar os materiais dessa sessão")
	public void estranho_tenta_consultar() {
		autenticarComo("estranho");
		capturar(() -> servico.listarPorSessao(SESSAO));
	}

	@Então("a operação é recusada")
	public void verificar_recusada() {
		assertNotNull(excecaoCapturada);
	}

	private UsuarioIdentificador identificadorDoPapel(String papel) {
		return switch (papel) {
			case "monitor" -> MONITOR;
			case "professor" -> PROFESSOR;
			case "aluno participante" -> ALUNO;
			default -> ESTRANHO;
		};
	}

	private void autenticarComo(String papel) {
		var identificador = identificadorDoPapel(papel);
		var papelAutorizacao = papel.equals("professor") ? Autorizacao.PROFESSOR : Autorizacao.ALUNO;
		var email = papel.replace(" ", "") + "@cem.edu.br";

		when(seguranca.getUsuario()).thenReturn(email);
		when(seguranca.possuiAutorizacao(anyString())).thenReturn(false);
		when(seguranca.possuiAutorizacao(papelAutorizacao.name())).thenReturn(true);

		var usuario = new Usuario(Optional.of(identificador), "Usuário de teste", new UsuarioEmail(email),
				new UsuarioSenha("Cem@2026!"), papelAutorizacao, null, null, UsuarioSituacao.ATIVO);
		when(usuarios.buscarPorEmail(any())).thenReturn(usuario);
		when(usuarios.buscarPorIdentificador(identificador)).thenReturn(usuario);

		if (identificador.equals(MONITOR)) {
			when(sessoes.existePorMonitor(identificador)).thenReturn(true);
		}
	}

	private void capturar(Runnable acao) {
		try {
			acao.run();
		} catch (RuntimeException excecao) {
			excecaoCapturada = excecao;
		}
	}
}
