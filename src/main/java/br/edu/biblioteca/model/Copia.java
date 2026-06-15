package br.edu.biblioteca.model;

// ASSOCIAÇÃO: a Cópia mantém referência à Obra à qual pertence (back-reference da composição).
public class Copia {
    private int id;
    private Obra obra;
    private String codigoTombo;
    private StatusCopia status = StatusCopia.DISPONIVEL;

    public Copia() {}

    public Copia(int id, Obra obra, String codigoTombo, StatusCopia status) {
        this.id = id;
        this.obra = obra;
        this.codigoTombo = codigoTombo;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Obra getObra() { return obra; }
    public void setObra(Obra obra) { this.obra = obra; }

    public String getCodigoTombo() { return codigoTombo; }
    public void setCodigoTombo(String codigoTombo) { this.codigoTombo = codigoTombo; }

    public StatusCopia getStatus() { return status; }
    public void setStatus(StatusCopia status) { this.status = status; }

    @Override
    public String toString() {
        return codigoTombo + (obra != null ? " — " + obra.getTitulo() : "") + " [" + status + "]";
    }
}
