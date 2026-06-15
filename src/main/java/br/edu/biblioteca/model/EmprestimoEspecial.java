package br.edu.biblioteca.model;

import java.math.BigDecimal;
import java.time.LocalDate;

// HERANÇA: estende Emprestimo.
// POLIMORFISMO: sobrescreve calcularMulta() aplicando um fator de desconto.
public class EmprestimoEspecial extends Emprestimo {

    public static final BigDecimal FATOR_DESCONTO = new BigDecimal("0.5");

    @Override
    public BigDecimal calcularMulta(LocalDate dataReferencia) {
        return super.calcularMulta(dataReferencia).multiply(FATOR_DESCONTO);
    }
}
