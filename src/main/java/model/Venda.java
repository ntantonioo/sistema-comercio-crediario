package model;

import java.util.ArrayList;
import java.time.LocalDate;

public class Venda {

    private Cliente cliente;
    private String idVenda;
    private Vendedor vendedor;
    private ArrayList<Produto> listaDeProdutos;
    private ArrayList<Parcela> listaDeParcelas;
    private LocalDate dataDeVenda;


    public Venda (String idVenda, Cliente cliente, Vendedor vendedor) {
        this.idVenda = idVenda;
        this.cliente = cliente;
        this.vendedor = vendedor;
        this.listaDeProdutos = new ArrayList<>();
        this.listaDeParcelas = new ArrayList<>();
        this.dataDeVenda = LocalDate.now();
    }

    //Adicionar produtos individualmente
    public void adicionarProduto(Produto produto) {
        this.listaDeProdutos.add(produto);
    }

    public void gerarCrediario(int quantidadeDeParcelas) {
        double valorTotal = 0;

        //Somando o valor de todos os produtos da lista
        for (Produto p : listaDeProdutos) {
            valorTotal += p.getPrecoProduto();
        }

        //calculando o valor de cada parcela
        double valorDaParcela = valorTotal / quantidadeDeParcelas;

        //criando os objetos Parcela e adicionando à lista
        for (int i = 1; i <= quantidadeDeParcelas; i++) {

            //calculando o vencimento
            LocalDate vencimento = dataDeVenda.plusMonths(i);

            //instancia uma nova parcela
            Parcela novaParcela = new Parcela(i, valorDaParcela, vencimento, false);

            //Por fim, guarda na lista
            this.listaDeParcelas.add(novaParcela);
        }
    }

    public String getIdVenda() {
        return idVenda;
    }
    public void setIdVenda(String idVenda) {
        this.idVenda = idVenda;
    }
    public Cliente getCliente() {
        return cliente;
    }
    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }
    public Vendedor getVendedor() {
        return vendedor;
    }
    public void setVendedor(Vendedor vendedor) {
        this.vendedor = vendedor;
    }
    public ArrayList<Produto> getListaDeProdutos() {
        return listaDeProdutos;
    }
    public void setListaDeProdutos(ArrayList<Produto> listaDeProdutos) {
        this.listaDeProdutos = listaDeProdutos;
    }
    public LocalDate getDataDeVenda() {
        return dataDeVenda;
    }
    public void setDataDeVenda(LocalDate dataDeVenda) {
        this.dataDeVenda = dataDeVenda;
    }
    public ArrayList<Parcela> getListaDeParcelas() {
        return listaDeParcelas;
    }
    public void setListaDeParcelas(ArrayList<Parcela> listaDeParcelas) {
        this.listaDeParcelas = listaDeParcelas;
    }
}
