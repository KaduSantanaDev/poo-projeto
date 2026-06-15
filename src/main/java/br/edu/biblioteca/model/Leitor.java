package br.edu.biblioteca.model;

import java.time.LocalDate;

// HERANÇA: estende Pessoa.
// POLIMORFISMO: sobrescreve descricaoPapel().
public class Leitor extends Pessoa {
    private String matricula;
    private LocalDate dataInscricao;

    public Leitor() {}

    public Leitor(int id, String nome, String cpf, String email, String telefone,
                  String matricula, LocalDate dataInscricao) {
        super(id, nome, cpf, email, telefone);
        this.matricula = matricula;
        this.dataInscricao = dataInscricao;
    }

    @Override
    public String descricaoPapel() { return "Leitor"; }

    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }

    public LocalDate getDataInscricao() { return dataInscricao; }
    public void setDataInscricao(LocalDate dataInscricao) { this.dataInscricao = dataInscricao; }
}
