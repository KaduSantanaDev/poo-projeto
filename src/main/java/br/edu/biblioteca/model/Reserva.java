package br.edu.biblioteca.model;

import java.time.LocalDate;

// ASSOCIAÇÃO: relaciona um Leitor a uma Obra (muitos-para-muitos materializado pela reserva).
public class Reserva {
    private int id;
    private Leitor leitor;
    private Obra obra;
    private LocalDate dataReserva;
    private StatusReserva status = StatusReserva.ATIVA;

    public Reserva() {}

    public Reserva(int id, Leitor leitor, Obra obra, LocalDate dataReserva, StatusReserva status) {
        this.id = id;
        this.leitor = leitor;
        this.obra = obra;
        this.dataReserva = dataReserva;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Leitor getLeitor() { return leitor; }
    public void setLeitor(Leitor leitor) { this.leitor = leitor; }

    public Obra getObra() { return obra; }
    public void setObra(Obra obra) { this.obra = obra; }

    public LocalDate getDataReserva() { return dataReserva; }
    public void setDataReserva(LocalDate dataReserva) { this.dataReserva = dataReserva; }

    public StatusReserva getStatus() { return status; }
    public void setStatus(StatusReserva status) { this.status = status; }
}
