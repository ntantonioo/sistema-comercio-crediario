package model;

public class Cliente {

    private String nomeCliente;
    private String cpf;
    private String cidade;

    public Cliente(String nomeCliente, String cpf, String cidade) {
        this.nomeCliente = nomeCliente;
        this.cpf = cpf;
        this.cidade = cidade;
    }
    public String getNomeCliente() {
        return nomeCliente;
    }
    public void setNomeCliente(String nomeCliente) {
        this.nomeCliente = nomeCliente;
    }
    public String getCpf() {
        return cpf;
    }
    public void setCpf(String cpf) {
        this.cpf = cpf;
    }
    public String getCidade() {
        return cidade;
    }
    public void setCidade(String cidade) {
        this.cidade = cidade;
    }


}
