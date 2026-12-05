package br.com.cem.dominio.monitoria.material.spi;

import java.util.Collection;

import br.com.cem.dominio.monitoria.material.Material;
import br.com.cem.dominio.monitoria.material.MaterialIdentificador;
import br.com.cem.dominio.monitoria.sessao.SessaoIdentificador;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;

public interface IMaterialRepositorio extends IAgregadoRepositorio<MaterialIdentificador, Material> {
	Collection<Material> listarPorSessao(SessaoIdentificador sessao);
}
