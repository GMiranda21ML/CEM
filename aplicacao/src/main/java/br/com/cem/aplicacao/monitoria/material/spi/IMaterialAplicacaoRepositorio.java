package br.com.cem.aplicacao.monitoria.material.spi;

import br.com.cem.aplicacao.monitoria.material.MaterialConsulta;
import br.com.cem.aplicacao.monitoria.material.MaterialProjecao;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;

public interface IMaterialAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<MaterialProjecao, MaterialConsulta> {}
