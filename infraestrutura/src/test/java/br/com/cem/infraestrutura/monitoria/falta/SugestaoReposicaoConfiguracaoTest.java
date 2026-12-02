package br.com.cem.infraestrutura.monitoria.falta;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import br.com.cem.dominio.acesso.campus.spi.ICampusRepositorio;
import br.com.cem.dominio.acesso.usuario.spi.IUsuarioRepositorio;
import br.com.cem.dominio.monitoria.alerta.spi.IAlertaRepositorio;
import br.com.cem.dominio.monitoria.alerta.spi.ICoordenadoresAlertaServico;
import br.com.cem.dominio.monitoria.disponibilidade.spi.IDisponibilidadeRepositorio;
import br.com.cem.dominio.monitoria.falta.FaltaServico;
import br.com.cem.dominio.monitoria.falta.IEstrategiaSugestaoReposicao;
import br.com.cem.dominio.monitoria.falta.SugestaoReposicaoPorDisponibilidade;
import br.com.cem.dominio.monitoria.falta.spi.IFaltaRepositorio;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;
import br.com.cem.dominio.spi.IEnviadorEmailServico;
import br.com.cem.dominio.spi.IRelogioServico;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class SugestaoReposicaoConfiguracaoTest {
	@Test
	void injetaEstrategiaPadraoNoServicoDeFaltas() {
		new ApplicationContextRunner()
				.withUserConfiguration(SugestaoReposicaoConfiguracao.class)
				.withBean(ISegurancaServico.class, () -> mock(ISegurancaServico.class))
				.withBean(IFaltaRepositorio.class, () -> mock(IFaltaRepositorio.class))
				.withBean(IUsuarioRepositorio.class, () -> mock(IUsuarioRepositorio.class))
				.withBean(IRelogioServico.class, () -> mock(IRelogioServico.class))
				.withBean(ISessaoRepositorio.class, () -> mock(ISessaoRepositorio.class))
				.withBean(IDisponibilidadeRepositorio.class, () -> mock(IDisponibilidadeRepositorio.class))
				.withBean(ICampusRepositorio.class, () -> mock(ICampusRepositorio.class))
				.withBean(IAlertaRepositorio.class, () -> mock(IAlertaRepositorio.class))
				.withBean(IEnviadorEmailServico.class, () -> mock(IEnviadorEmailServico.class))
				.withBean(ICoordenadoresAlertaServico.class, () -> mock(ICoordenadoresAlertaServico.class))
				.withBean(FaltaServico.class)
				.run(contexto -> {
					assertNull(contexto.getStartupFailure());
					assertInstanceOf(SugestaoReposicaoPorDisponibilidade.class,
							contexto.getBean(IEstrategiaSugestaoReposicao.class));
					assertNotNull(contexto.getBean(FaltaServico.class));
				});
	}
}
