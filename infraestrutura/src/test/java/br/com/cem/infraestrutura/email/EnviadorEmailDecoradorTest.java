package br.com.cem.infraestrutura.email;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import br.com.cem.dominio.spi.IEnviadorEmailServico;

import org.junit.jupiter.api.Test;

class EnviadorEmailDecoradorTest {
	@Test
	void comAssinaturaAcrescentaAssinaturaAoCorpoERepassaOEnvio() {
		var decorado = mock(IEnviadorEmailServico.class);
		var enviador = new EnviadorEmailComAssinatura(decorado);

		enviador.enviar("aluno@cem.edu.br", "Assunto", "Corpo");

		verify(decorado).enviar(eq("aluno@cem.edu.br"), eq("Assunto"), contains("Corpo"));
		verify(decorado).enviar(anyString(), anyString(), contains("CEM"));
	}

	@Test
	void toleranteCapturaFalhaDoDecoradoSemPropagar() {
		var decorado = mock(IEnviadorEmailServico.class);
		doThrow(new RuntimeException("SMTP indisponível")).when(decorado).enviar(anyString(), anyString(),
				anyString());
		var enviador = new EnviadorEmailTolerante(decorado);

		assertDoesNotThrow(() -> enviador.enviar("aluno@cem.edu.br", "Assunto", "Corpo"));
	}

	@Test
	void toleranteRepassaEnvioQuandoNaoHaFalha() {
		var decorado = mock(IEnviadorEmailServico.class);
		var enviador = new EnviadorEmailTolerante(decorado);

		enviador.enviar("aluno@cem.edu.br", "Assunto", "Corpo");

		verify(decorado).enviar("aluno@cem.edu.br", "Assunto", "Corpo");
	}

	@Test
	void decoradoresCompostosAcrescentamAssinaturaEToleramFalha() {
		var decorado = mock(IEnviadorEmailServico.class);
		doThrow(new RuntimeException("Sem SMTP")).when(decorado).enviar(anyString(), anyString(), anyString());
		IEnviadorEmailServico enviador = new EnviadorEmailTolerante(new EnviadorEmailComAssinatura(decorado));

		assertDoesNotThrow(() -> enviador.enviar("aluno@cem.edu.br", "Assunto", "Corpo"));
		verify(decorado).enviar(anyString(), anyString(), contains("CEM"));
	}

	@Test
	void consoleNaoLancaExcecao() {
		var enviador = new EnviadorEmailConsole();

		assertDoesNotThrow(() -> enviador.enviar("aluno@cem.edu.br", "Assunto", "Corpo"));
	}
}
