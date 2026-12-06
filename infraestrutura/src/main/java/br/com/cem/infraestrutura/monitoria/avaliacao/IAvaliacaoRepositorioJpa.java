package br.com.cem.infraestrutura.monitoria.avaliacao;

import java.time.LocalDateTime;
import java.util.List;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoProjecao;
import br.com.cem.aplicacao.monitoria.avaliacao.SessaoPendenteProjecao;

public interface IAvaliacaoRepositorioJpa extends JpaRepository<AvaliacaoJpa, Long> {
	@Query("""
			select count(a) > 0
			  from AvaliacaoJpa a
			 where a.sessao = :sessao
			   and a.autor.identificador = :autor
			""")
	boolean existePorSessaoEAutor(String sessao, Long autor);

	@Query("""
			select new br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoProjecao(a.identificador, a.sessao, u.identificador, u.nome, a.perfil, a.nota, a.comentario, a.registradaEm, a.atualizadaEm, d.nome)
			  from AvaliacaoJpa a
			  join a.autor u
			  left join SessaoJpa s on a.sessao = cast(s.identificador as String)
			  left join s.disciplina d
			 where u.identificador = :autor
			   and (:sessao is null or a.sessao = :sessao)
			""")
	Page<AvaliacaoProjecao> pesquisarProprias(Long autor, @Nullable String sessao, Pageable pageable);

	@Query("""
			select new br.com.cem.aplicacao.monitoria.avaliacao.AvaliacaoProjecao(a.identificador, a.sessao, u.identificador, u.nome, a.perfil, a.nota, a.comentario, a.registradaEm, a.atualizadaEm)
			  from AvaliacaoJpa a
			  join a.autor u
			 where a.sessao = :sessao
			""")
	Page<AvaliacaoProjecao> pesquisarDaSessao(String sessao, Pageable pageable);

	@Query("select coalesce(avg(a.nota), 0) from AvaliacaoJpa a where a.sessao = :sessao")
	double calcularMedia(String sessao);

	@Query("""
			select new br.com.cem.aplicacao.monitoria.avaliacao.SessaoPendenteProjecao(
			    s.identificador, s.fim, case when s.monitor.identificador = :participante then true else false end,
			    s.disciplina.nome)
			  from SessaoJpa s
			 where s.cancelada = false and s.fim between :limite and :agora
			   and (s.monitor.identificador = :participante or exists (
			       select 1 from SessaoJpa vinculada join vinculada.alunos aluno
			        where vinculada = s and aluno.identificador = :participante))
			   and not exists (select 1 from FaltaJpa f where f.sessao = s
			       and (f.pessoa = s.monitor or f.pessoa.identificador = :participante))
			   and not exists (select 1 from AvaliacaoJpa a
			       where a.sessao = cast(s.identificador as String) and a.autor.identificador = :participante)
			 order by s.fim desc, s.identificador desc
			""")
	List<SessaoPendenteProjecao> pesquisarPendentes(Long participante, LocalDateTime limite, LocalDateTime agora);
}
