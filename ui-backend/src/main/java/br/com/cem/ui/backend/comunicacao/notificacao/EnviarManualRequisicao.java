package br.com.cem.ui.backend.comunicacao.notificacao;

import java.util.List;

import br.com.cem.dominio.Autorizacao;

public record EnviarManualRequisicao(List<Autorizacao> papeis, String titulo, String texto) {
}
