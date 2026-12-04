package br.csi.avaliadordeprojetos.model.aluno;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface AlunoRepository extends JpaRepository<Aluno, Long>
{
    public Aluno findAlunoByUuid(UUID uuid);
    public void deleteAlunoByUuid(UUID uuid);

    @Query(value = "SELECT a.id AS id, a.uuid AS uuid, a.nome AS nome, a.matricula AS matricula, a.email AS email " +
            "FROM alunos a WHERE a.idprojeto = :id", nativeQuery = true)
    List<AlunoDTO> findAlunosByProjeto(@Param("id") Long id);
}
