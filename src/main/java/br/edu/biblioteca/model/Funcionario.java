package br.edu.biblioteca.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// HERANÇA: estende Pessoa.
// POLIMORFISMO: sobrescreve descricaoPapel().
public class Funcionario extends Pessoa {
    private String cargo;
    private BigDecimal salario;
    private LocalDate dataAdmissao;

    public Funcionario() {}

    public Funcionario(int id, String nome, String cpf, String email, String telefone,
                       String cargo, BigDecimal salario, LocalDate dataAdmissao) {
        super(id, nome, cpf, email, telefone);
        this.cargo = cargo;
        this.salario = salario;
        this.dataAdmissao = dataAdmissao;
    }

    @Override
    public String descricaoPapel() { return "Funcionário - " + cargo; }

    public String getCargo() { return cargo; }
    public void setCargo(String cargo) { this.cargo = cargo; }

    public BigDecimal getSalario() { return salario; }
    public void setSalario(BigDecimal salario) { this.salario = salario; }

    public LocalDate getDataAdmissao() { return dataAdmissao; }
    public void setDataAdmissao(LocalDate dataAdmissao) { this.dataAdmissao = dataAdmissao; }
}
