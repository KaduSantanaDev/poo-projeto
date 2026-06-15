package br.edu.biblioteca.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// AGREGAÇÃO: o Empréstimo agrega um Leitor, uma Cópia e um Funcionário —
// objetos com identidade e ciclo de vida independentes do empréstimo.
// POLIMORFISMO: calcularMulta() é sobrescrito em EmprestimoEspecial.
public class Emprestimo {
    public static final BigDecimal MULTA_DIARIA = new BigDecimal("1.50");

    private int id;
    private Leitor leitor;
    private Copia copia;
    private Funcionario funcionario;
    private LocalDate dataEmprestimo;
    private LocalDate dataDevolucaoPrevista;
    private LocalDate dataDevolucaoReal;

    public Emprestimo() {}

    public Emprestimo(int id, Leitor leitor, Copia copia, Funcionario funcionario,
                      LocalDate dataEmprestimo, LocalDate dataDevolucaoPrevista,
                      LocalDate dataDevolucaoReal) {
        this.id = id;
        this.leitor = leitor;
        this.copia = copia;
        this.funcionario = funcionario;
        this.dataEmprestimo = dataEmprestimo;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
        this.dataDevolucaoReal = dataDevolucaoReal;
    }

    public BigDecimal calcularMulta(LocalDate dataReferencia) {
        LocalDate base = dataReferencia != null ? dataReferencia : LocalDate.now();
        if (!base.isAfter(dataDevolucaoPrevista)) return BigDecimal.ZERO;
        long dias = ChronoUnit.DAYS.between(dataDevolucaoPrevista, base);
        return MULTA_DIARIA.multiply(BigDecimal.valueOf(dias));
    }

    public boolean estaDevolvido() { return dataDevolucaoReal != null; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Leitor getLeitor() { return leitor; }
    public void setLeitor(Leitor leitor) { this.leitor = leitor; }

    public Copia getCopia() { return copia; }
    public void setCopia(Copia copia) { this.copia = copia; }

    public Funcionario getFuncionario() { return funcionario; }
    public void setFuncionario(Funcionario funcionario) { this.funcionario = funcionario; }

    public LocalDate getDataEmprestimo() { return dataEmprestimo; }
    public void setDataEmprestimo(LocalDate dataEmprestimo) { this.dataEmprestimo = dataEmprestimo; }

    public LocalDate getDataDevolucaoPrevista() { return dataDevolucaoPrevista; }
    public void setDataDevolucaoPrevista(LocalDate dataDevolucaoPrevista) {
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }

    public LocalDate getDataDevolucaoReal() { return dataDevolucaoReal; }
    public void setDataDevolucaoReal(LocalDate dataDevolucaoReal) {
        this.dataDevolucaoReal = dataDevolucaoReal;
    }
}
