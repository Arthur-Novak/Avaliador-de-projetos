package br.csi.avaliadordeprojetos.model.aluno;

import java.util.UUID;

public interface AlunoDTO {
    Long getId();
    UUID getUuid();
    String getNome();
    String getMatricula();
    String getEmail();
}