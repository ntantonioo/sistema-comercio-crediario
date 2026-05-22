package model;

public class Vendedor {

    private String nomeVendedor;
    private String idVendedor;

    public Vendedor (String nomeVendedor, String idVendedor) {
        this.nomeVendedor = nomeVendedor;
        this.idVendedor = idVendedor;
    }

    public String getNomeVendedor() {
        return nomeVendedor;
    }
    public void setNomeVendedor(String nomeVendedor) {
        this.nomeVendedor = nomeVendedor;
    }
    public String getIdVendedor() {
        return idVendedor;
    }
    public void setIdVendedor(String idVendedor) {
        this.idVendedor = idVendedor;
    }
}

