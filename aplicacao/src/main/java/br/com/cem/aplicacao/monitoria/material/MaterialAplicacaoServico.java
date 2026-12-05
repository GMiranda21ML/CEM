package br.com.cem.aplicacao.monitoria.material;

import br.com.cem.aplicacao.monitoria.material.spi.IMaterialAplicacaoRepositorio;
import br.com.cem.dominio.monitoria.material.Material;
import br.com.cem.dominio.monitoria.material.MaterialIdentificador;
import br.com.cem.dominio.monitoria.material.MaterialServico;

import dev.sauloaraujo.d5.framework.aplicacao.impl.AgregadoAplicacaoServicoAbstrato;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;

public final class MaterialAplicacaoServico extends AgregadoAplicacaoServicoAbstrato<MaterialIdentificador, Material,
		AgregadoAutorizacoes<Material>, MaterialProjecao, MaterialConsulta> {
	public MaterialAplicacaoServico(IMaterialAplicacaoRepositorio repositorio, MaterialServico servico) {
		super(repositorio, servico);
	}
}
