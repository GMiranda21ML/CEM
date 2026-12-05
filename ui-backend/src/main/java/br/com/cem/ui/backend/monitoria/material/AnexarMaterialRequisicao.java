package br.com.cem.ui.backend.monitoria.material;

import br.com.cem.dominio.monitoria.sessao.SessaoIdentificador;

public record AnexarMaterialRequisicao(SessaoIdentificador sessao, String titulo, String link) {
}
