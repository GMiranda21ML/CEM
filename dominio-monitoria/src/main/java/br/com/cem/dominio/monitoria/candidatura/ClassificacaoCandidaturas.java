package br.com.cem.dominio.monitoria.candidatura;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Iterator: percorre as candidaturas de uma seleção na ordem de classificação (resultado final,
 * depois CR e depois a inscrição mais antiga), sem expor como a classificação é calculada.
 * Candidaturas canceladas não entram na classificação.
 */
public final class ClassificacaoCandidaturas implements Iterable<Candidatura> {
	private final List<Candidatura> candidaturas;

	public ClassificacaoCandidaturas(Collection<Candidatura> candidaturas) {
		Objects.requireNonNull(candidaturas);
		this.candidaturas =
				candidaturas.stream()
						.filter(c -> c.getSituacao() != CandidaturaSituacao.CANCELADA)
						.toList();
	}

	@Override
	public Iterator<Candidatura> iterator() {
		return new IteradorClassificacao();
	}

	/** Indica se há candidatura pendente, já entrevistada, mais bem classificada que a informada. */
	public boolean existePendenteAFrente(Candidatura candidatura) {
		Objects.requireNonNull(candidatura);
		for (var atual : this) {
			if (Objects.equals(atual.getIdentificador(), candidatura.getIdentificador())) {
				return false;
			}
			if (atual.getSituacao() == CandidaturaSituacao.PENDENTE
					&& atual.getNotaEntrevista().isPresent()) {
				return true;
			}
		}
		return false;
	}

	private final class IteradorClassificacao implements Iterator<Candidatura> {
		private final Comparator<Candidatura> comparador = Candidatura.comparadorClassificacao();
		private final List<Candidatura> restantes = new ArrayList<>(candidaturas);

		@Override
		public boolean hasNext() {
			return !restantes.isEmpty();
		}

		@Override
		public Candidatura next() {
			if (restantes.isEmpty()) {
				throw new NoSuchElementException("Não há mais candidaturas na classificação");
			}
			var melhor = restantes.getFirst();
			for (var candidata : restantes) {
				if (comparador.compare(candidata, melhor) < 0) {
					melhor = candidata;
				}
			}
			restantes.remove(melhor);
			return melhor;
		}
	}
}
