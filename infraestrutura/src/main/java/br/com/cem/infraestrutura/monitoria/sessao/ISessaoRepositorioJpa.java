package br.com.cem.infraestrutura.monitoria.sessao;

import br.com.cem.aplicacao.monitoria.sessao.CampusAgendaProjecao;
import br.com.cem.aplicacao.monitoria.sessao.PessoaAgendaProjecao;
import br.com.cem.aplicacao.monitoria.sessao.SessaoProjecao;

import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ISessaoRepositorioJpa extends JpaRepository<SessaoJpa, Long> {
	@Query("""
			select s from SessaoJpa s
			where s.disciplina.identificador = :disciplina
			  and s.cancelada = false
			  and s.inicio >= :inicio
			  and s.inicio < :fimExclusivo
			  and s.fim <= :agora
			  and exists (select 1 from SessaoJpa vinculada join vinculada.alunos aluno
			              where vinculada = s and aluno.identificador = :beneficiario)
			  and not exists (select 1 from FaltaJpa falta
			                  where falta.sessao = s and falta.pessoa.identificador = :beneficiario)
			""")
	List<SessaoJpa> listarValidasParaCertificadoDeAluno(Long beneficiario, Long disciplina,
			LocalDateTime inicio, LocalDateTime fimExclusivo, LocalDateTime agora);

	@Query("""
			select s from SessaoJpa s
			where s.disciplina.identificador = :disciplina
			  and s.monitor.identificador = :beneficiario
			  and s.cancelada = false
			  and s.inicio >= :inicio
			  and s.inicio < :fimExclusivo
			  and s.fim <= :agora
			  and not exists (select 1 from FaltaJpa falta
			                  where falta.sessao = s and falta.pessoa.identificador = :beneficiario)
			""")
	List<SessaoJpa> listarValidasParaCertificadoDeMonitor(Long beneficiario, Long disciplina,
			LocalDateTime inicio, LocalDateTime fimExclusivo, LocalDateTime agora);

	@Query("select count(s) > 0 from SessaoJpa s where s.monitor.identificador = :monitor")
	boolean existePorMonitor(Long monitor);

	@EntityGraph(attributePaths = {"alunos", "respostas", "disciplina", "professor", "monitor", "campus"})
	@Query("""
			select s from SessaoJpa s
			where lower(s.disciplina.nome) = lower(:disciplina)
			   or lower(s.disciplina.codigo) = lower(:disciplina)
			""")
	List<SessaoJpa> listarPorDisciplina(String disciplina);

	@EntityGraph(attributePaths = {"alunos", "respostas", "disciplina", "professor", "monitor", "campus"})
	@Query("select s from SessaoJpa s where s.monitor.identificador = :monitor and s.cancelada = false")
	List<SessaoJpa> listarPorMonitor(Long monitor);

	@EntityGraph(attributePaths = {"alunos", "respostas"})
	@Query("select s from SessaoJpa s where s.cancelada = false and s.inicio between :agora and :limite")
	List<SessaoJpa> listarFuturas(LocalDateTime agora, LocalDateTime limite);

	@Override
	@EntityGraph(attributePaths = {"alunos", "respostas"})
	Optional<SessaoJpa> findById(Long identificador);

	@Query(
"""
select new br.com.cem.aplicacao.monitoria.sessao.PessoaAgendaProjecao(u.identificador,u.nome,u.papel,u.curso)
from UsuarioJpa u where u.situacao=br.com.cem.dominio.acesso.usuario.UsuarioSituacao.ATIVO and
(:coordenador=true or u.identificador=:usuario or (:curso is not null and lower(u.curso)=lower(:curso)) or exists
(select 1 from SessaoJpa s where
 (s.professor.identificador=:usuario or s.monitor.identificador=:usuario or exists
  (select 1 from SessaoJpa s2 join s2.alunos a where s2=s and a.identificador=:usuario))
 and (s.professor=u or s.monitor=u or u member of s.alunos)))
order by u.nome
""")
	List<PessoaAgendaProjecao> pessoas(boolean coordenador, Long usuario, @Nullable String curso);

	@Query(
"""
select new br.com.cem.aplicacao.monitoria.sessao.CampusAgendaProjecao(c.identificador,c.nome)
from CampusJpa c where c.situacao=br.com.cem.dominio.acesso.campus.CampusSituacao.ATIVO order by c.nome
""")
	List<CampusAgendaProjecao> campusAtivos();

	@Query(
"""
select new br.com.cem.aplicacao.monitoria.sessao.SessaoProjecao(a.identificador, a.disciplina.nome, a.professor.identificador, a.monitor.identificador, a.campus.identificador, coalesce(a.sala, 'Sala não informada'), a.inicio, a.fim, a.cancelada, a.inicioAnterior) from SessaoJpa a where (:coordenador = true or a.monitor.identificador = :usuario or a.professor.identificador = :usuario or exists (select 1 from SessaoJpa s join s.alunos u where s = a and u.identificador = :usuario)) and (:texto is null or lower(a.disciplina.nome) like :texto escape '\\' or lower(a.disciplina.codigo) like :texto escape '\\')
""")
	Page<SessaoProjecao> pesquisar(
			boolean coordenador, Long usuario, @Nullable String texto, Pageable pageable);

	@Query(
			"select count(a)>0 from SessaoJpa a where a.cancelada=false and a.inicio < :fim and"
					+ " a.fim > :inicio and (a.monitor.identificador=:monitor or"
					+ " a.monitor.identificador=:aluno or exists (select 1 from SessaoJpa s join"
					+ " s.alunos u where s=a and (u.identificador=:aluno or"
					+ " u.identificador=:monitor))) and (:ignorada is null or a.identificador<>:ignorada)")
	boolean conflita(
			Long monitor,
			Long aluno,
			LocalDateTime inicio,
			LocalDateTime fim,
			@Nullable Long ignorada);
}
