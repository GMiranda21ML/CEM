package br.com.cem.infraestrutura.monitoria.falta;

import br.com.cem.dominio.acesso.campus.spi.ICampusRepositorio;
import br.com.cem.dominio.monitoria.disponibilidade.spi.IDisponibilidadeRepositorio;
import br.com.cem.dominio.monitoria.falta.IEstrategiaSugestaoReposicao;
import br.com.cem.dominio.monitoria.falta.SugestaoReposicaoPorDisponibilidade;
import br.com.cem.dominio.monitoria.sessao.spi.ISessaoRepositorio;
import br.com.cem.dominio.spi.IRelogioServico;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class SugestaoReposicaoConfiguracao {
	@Bean
	IEstrategiaSugestaoReposicao estrategiaSugestaoReposicao(
			ISessaoRepositorio sessoes,
			IDisponibilidadeRepositorio disponibilidades,
			ICampusRepositorio campus,
			IRelogioServico relogio) {
		return new SugestaoReposicaoPorDisponibilidade(sessoes, disponibilidades, campus, relogio);
	}
}
