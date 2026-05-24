package view;

import javax.swing.*;
import java.awt.*;
import model.*;
import repository.*;
import java.util.ArrayList;


public class TelaPrincipal extends JFrame {

    // Listas compartilhadas entre todas as abas
    private ArrayList<Cliente> listaDeClientes;
    private ArrayList<Produto> estoqueDeProdutos;
    private ArrayList<Vendedor> listaDeVendedores;
    private ArrayList<Venda> historicoDeVendas;

    public TelaPrincipal() {
        // Inicializa o banco e carrega os dados
        ClienteDAO.criarTabela();
        ProdutoDAO.criarTabela();
        VendedorDAO.criarTabela();
        VendaDAO.criarTabelas();

        listaDeClientes  = ClienteDAO.carregarDoBanco();
        estoqueDeProdutos = ProdutoDAO.carregarDoBanco();
        listaDeVendedores = VendedorDAO.carregarDoBanco();
        historicoDeVendas = VendaDAO.carregarDoBanco(listaDeClientes, estoqueDeProdutos, listaDeVendedores);

        // Configurações da janela principal
        setTitle("Crediário Compre Bem");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centraliza na tela

        // Painel de abas
        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Clientes",   new AbaClientes(listaDeClientes));
        abas.addTab("Produtos",   new AbaProdutos(estoqueDeProdutos));
        abas.addTab("Vendedores", new AbaVendedores(listaDeVendedores, historicoDeVendas));
        AbaParcelas abaParcelas = new AbaParcelas(historicoDeVendas);
        AbaVendas abaVendas = new AbaVendas(listaDeClientes, estoqueDeProdutos, listaDeVendedores, historicoDeVendas, abaParcelas);
        abas.addTab("Vendas", abaVendas);
        abas.addTab("Parcelas", abaParcelas);

        add(abas);
        setVisible(true);
    }

    // Ponto de entrada do sistema
    public static void main(String[] args) {
        SwingUtilities.invokeLater(TelaPrincipal::new);
    }
}