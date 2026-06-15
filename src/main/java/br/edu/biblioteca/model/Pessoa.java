package br.edu.biblioteca.model;

// HERANÇA: superclasse abstrata de Leitor e Funcionario.
// POLIMORFISMO: método abstrato descricaoPapel() é sobrescrito nas subclasses.
public abstract class Pessoa {
    private int id;
    private String nome;
    private String cpf;
    private String email;
    private String telefone;

    protected Pessoa() {}

    protected Pessoa(int id, String nome, String cpf, String email, String telefone) {
        this.id = id;
        this.nome = nome;
        this.cpf = cpf;
        this.email = email;
        this.telefone = telefone;
    }

    public abstract String descricaoPapel();

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefone() { return telefone; }
    public void setTelefone(String telefone) { this.telefone = telefone; }

    @Override
    public String toString() {
        return nome + " (" + descricaoPapel() + ")";
    }
}
