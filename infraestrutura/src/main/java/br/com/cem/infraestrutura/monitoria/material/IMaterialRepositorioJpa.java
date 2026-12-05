package br.com.cem.infraestrutura.monitoria.material;

import br.com.cem.aplicacao.monitoria.material.MaterialProjecao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface IMaterialRepositorioJpa extends JpaRepository<MaterialJpa, Long> {
	@Query("select m from MaterialJpa m where m.sessao.identificador = :sessao order by m.criadoEm desc")
	List<MaterialJpa> listarPorSessao(Long sessao);

	@Query("select new br.com.cem.aplicacao.monitoria.material.MaterialProjecao(m.identificador, m.titulo, m.link,"
			+ " m.autor.nome, m.criadoEm) from MaterialJpa m where m.sessao.identificador = :sessao")
	Page<MaterialProjecao> pesquisar(Long sessao, Pageable pageable);
}
