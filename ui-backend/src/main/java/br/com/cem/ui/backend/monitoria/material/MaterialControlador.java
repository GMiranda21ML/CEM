package br.com.cem.ui.backend.monitoria.material;

import java.util.Objects;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.cem.aplicacao.monitoria.material.MaterialAplicacaoServico;
import br.com.cem.aplicacao.monitoria.material.MaterialConsulta;
import br.com.cem.aplicacao.monitoria.material.MaterialProjecao;
import br.com.cem.dominio.monitoria.material.Material;
import br.com.cem.dominio.monitoria.material.MaterialIdentificador;
import br.com.cem.dominio.monitoria.material.MaterialServico;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;

@RestController
@RequestMapping(Backend.PREFIXO + "monitoria/material")
public class MaterialControlador extends AgregadoControladorAbstrato<MaterialIdentificador, Material,
		AgregadoAutorizacoes<Material>, MaterialProjecao, MaterialConsulta> {
	private final MaterialServico servico;

	public MaterialControlador(MaterialServico servico, MaterialAplicacaoServico servicoAplicacao) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
	}

	@PostMapping("anexar")
	public Material anexar(@RequestBody AnexarMaterialRequisicao requisicao) {
		Objects.requireNonNull(requisicao);

		return servico.anexar(requisicao.sessao(), requisicao.titulo(), requisicao.link());
	}
}
