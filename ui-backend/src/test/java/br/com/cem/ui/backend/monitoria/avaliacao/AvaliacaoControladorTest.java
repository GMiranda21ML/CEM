package br.com.cem.ui.backend.monitoria.avaliacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoAplicacaoServico;
import br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoConsulta;
import br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoOrdenacao;
import br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoPainel;
import br.com.cem.dominio.monitoria.avaliacao.AvaliacaoServico;

import dev.sauloaraujo.d5.framework.aplicacao.impl.ConsultaResultado;
import dev.sauloaraujo.d5.framework.ui.ExcecaoManipulador;

class AvaliacaoControladorTest {
	private final AvaliacaoServico servico = mock(AvaliacaoServico.class);
	private final AvaliacaoAplicacaoServico aplicacao = mock(AvaliacaoAplicacaoServico.class);
	private final org.springframework.test.web.servlet.MockMvc mvc = MockMvcBuilders
			.standaloneSetup(new AvaliacaoControlador(servico, aplicacao))
			.setControllerAdvice(new ExcecaoManipulador()).build();

	@Test
	void rejeitaNotaFracionariaAntesDeChamarDominio() throws Exception {
		mvc.perform(post("/backend/monitoria/avaliacao/registrar")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"sessao":"42","nota":4.8}
						"""))
				.andExpect(status().isUnprocessableContent())
				.andExpect(jsonPath("$.mensagem").value("A nota deve ser um número inteiro entre 1 e 5"));
		verifyNoInteractions(servico);
	}

	@Test
	void painelRecebePaginacaoERetornaAsDuasListas() throws Exception {
		when(aplicacao.pesquisarPainel(any())).thenAnswer(invocacao -> {
			AvaliacaoConsulta consulta = invocacao.getArgument(0);
			assertEquals(1, consulta.getIndicePagina());
			assertEquals(AvaliacaoOrdenacao.REGISTRADA_EM, consulta.getOrdenacao().orElseThrow());
			return new AvaliacaoPainel(List.of(), new ConsultaResultado<>(List.of(), 0));
		});

		mvc.perform(get("/backend/monitoria/avaliacao/painel")
				.param("ordenacao", "REGISTRADA_EM")
				.param("indicePagina", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.pendentes").isArray())
				.andExpect(jsonPath("$.avaliadas.total").value(0));
	}
}
