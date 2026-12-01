package br.com.cem.ui.backend.monitoria.avaliacao;

import org.jspecify.annotations.Nullable;

import tools.jackson.databind.JsonNode;

public record RegistrarAvaliacaoRequisicao(String sessao, @Nullable JsonNode nota, @Nullable String comentario) {
}
