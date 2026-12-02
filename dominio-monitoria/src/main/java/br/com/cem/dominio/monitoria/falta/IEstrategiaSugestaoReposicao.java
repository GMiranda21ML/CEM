package br.com.cem.dominio.monitoria.falta;

import br.com.cem.dominio.monitoria.sessao.Sessao;

import java.util.List;

/** Algoritmo de geração de horários para uma falta elegível à reposição. */
public interface IEstrategiaSugestaoReposicao {
	List<SugestaoReposicao> sugerir(Falta falta, Sessao sessao);
}
