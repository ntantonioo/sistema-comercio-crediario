package main;

import java.util.ArrayList;
import java.util.Scanner;
import model.*;
import java.time.format.DateTimeFormatter;

public class Principal {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        int opcao;

        ArrayList<Cliente> listaDeClientes  = new ArrayList<>();
        ArrayList<Produto> estoqueDeProdutos = new ArrayList<>();
        ArrayList<Venda> historicoDeVendas = new ArrayList<>();

        Cliente clienteCadastrado = null;

        do {

            System.out.println("\n=================================================");
            System.out.println("BEM VINDO AO PROGRAMA DO CREDIARIO COMPRE BEM\n" +
                    "=================================================\n" +
                    "1 - Cadastrar Cliente\n" +
                    "2 - Excluir Cliente\n" +
                    "3 - Cadastrar Venda\n" +
                    "4 - Listar Clientes\n" +
                    "5 - Cadastrar Produto no estoque\n" +
                    "6 - Buscar Venda por ID\n" +
                    "0 - Sair do Sistema\n" +
                    "Escolha a opção de funcionalidade que deseja\n");

            opcao = sc.nextInt();
            sc.nextLine();
            switch (opcao) {

                //Cadastrar cliente
                case 1: {
                    System.out.println("\n[CADASTRANDO CLIENTE]");
                    System.out.println("Digite o nome do cliente: ");
                    String nomeCliente = sc.nextLine();
                    System.out.println("Digite o CPF do cliente: ");
                    String cpf = sc.nextLine();

                    Cliente novoCliente = new Cliente(nomeCliente, cpf);
                    listaDeClientes.add(novoCliente);
                    System.out.println("  " + nomeCliente + " adicionado com sucesso!");
                    break;
                }
                //Excluir Cliente
                case 2: {
                    System.out.println("[EXCLUINDO CLIENTE]");
                    if (listaDeClientes.isEmpty()) {
                        System.out.println("A lista está vazia. Nenhum cliente foi encontrado");
                        break;
                    }

                    System.out.println("Digite o CPF do cliente que deseja excluir: ");
                    String cpfParaExcluir = sc.nextLine();

                    Cliente clienteEncontrado = null;

                    for (Cliente c : listaDeClientes) {
                        if (c.getCpf().equals(cpfParaExcluir)) {
                            clienteEncontrado = c;
                            break;
                        }
                    }
                    if (clienteEncontrado != null) {
                        listaDeClientes.remove(clienteEncontrado);
                        System.out.println("    Cliente " + clienteEncontrado.getNomeCliente() + "  removido(a) com sucesso!");

                    } else {
                        System.out.println("Nao encontramos nenhum cliente com esse CPF " + cpfParaExcluir);
                    }
                    break;
                }
                //Cadastrar Venda
                case 3: {
                    System.out.println("\n[CADASTRANDO UMA NOVA VENDA]");
                    if (listaDeClientes.isEmpty()) {
                        System.out.println("ERRO: Não há nenhum cliente cadastrado. Para realizar uma venda, cadastre primeiramente o cliente");
                        break;
                    }

                    System.out.println("Digite o CPF do cliente que está comprando");
                    String cpfComprador = sc.nextLine();
                    Cliente clienteEncontrado = null;

                    for (Cliente c : listaDeClientes) {
                        if (c.getCpf().equals(cpfComprador)) {
                            clienteEncontrado = c;
                            break;
                        }
                    }
                    if (clienteEncontrado == null) {
                        System.out.println(" Cliente não encontrado com o CPF informado: " + cpfComprador);
                        break;
                    }

                    String idVenda = "V-" + (int)(Math.random() * 10000);
                    Venda novaVenda = new Venda(idVenda, clienteEncontrado);
                    System.out.println(" Venda iniciada para " + clienteEncontrado.getNomeCliente());

                    String continuarProdutos;
                    do {
                        System.out.println("\n-----Adicionar Produto à Venda-----");
                        System.out.println("ID do Produto: ");
                        String idBuscado = sc.nextLine();

                        Produto produtoEncontrado = null;

                        for (Produto p : estoqueDeProdutos) {
                            if (p.getId().equals(idBuscado)) {
                                produtoEncontrado = p;
                                break;
                            }
                        }

                        if (produtoEncontrado != null) {
                            novaVenda.adicionarProduto(produtoEncontrado);
                            System.out.println( produtoEncontrado.getNomeProduto() + " adicionado(a) ao carrinho");
                        } else {
                            System.out.println(" ERRO: Produto com o ID: " + idBuscado + " não foi encontrado no estoque");
                        }
                        System.out.println("Deseja adicionar mais algum produto? (S/N)");
                        continuarProdutos = sc.nextLine().toUpperCase();

                    } while (continuarProdutos.equals("S"));

                    //Gerar Crediário (parcelas)
                    System.out.println("\nEm quantas parcelas deseja dividir o crediário?");
                    int qtdParcelas = sc.nextInt();
                    sc.nextLine();

                    historicoDeVendas.add(novaVenda);

                    //Chama o mét0do de gerar parcelas
                    novaVenda.gerarCrediario(qtdParcelas);

                    System.out.println("===================================================");
                    System.out.println(" VENDA E CREDIÁRIO GERADOS COM SUCESSO!");
                    System.out.println("ID da Venda: " + novaVenda.getIdVenda());
                    System.out.println("Cliente: " + novaVenda.getCliente().getNomeCliente());
                    System.out.println("Total de Parcelas: " + qtdParcelas);

                    System.out.println("\n--- EXTRATO DAS PARCELAS ---");
                    DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                    for (Parcela p : novaVenda.getListaDeParcelas()) {
                        System.out.println("Parcela nº " + p.getNUmeroDeParcelas() +
                                " | Vencimento: " + p.getDataDeVencimento().format(formatador) +
                                " | Valor: R$ " + String.format("%.2f", p.getValor()));
                    }
                    System.out.println("============================================================");
                    break;
                }
                //Listar Clientes
                case 4: {
                    System.out.println("\n[LISTA DE CLIENTES]");
                    if (listaDeClientes.isEmpty()) {
                        System.out.println("Nenhum cliente foi encontrado");
                    } else {
                        for (Cliente c : listaDeClientes) {
                            System.out.println("Nome: " + c.getNomeCliente() + " | CPF: " + c.getCpf());
                        }
                    }
                    break;
                }

                //Cadastrar produto no estoque
                case 5: {
                    System.out.println("\n[CADASTRANDO PRODUTO NO ESTOQUE");
                    System.out.println("Digite o ID do produto (ex:030)");
                    String idProd = sc.nextLine();
                    System.out.println("Digite o nome do produto: ");
                    String nomeProd = sc.nextLine();
                    System.out.println("Digite o preço do produto: ");
                    double precoProd = sc.nextDouble();
                    sc.nextLine();

                    Produto novoProd = new Produto(idProd, nomeProd, precoProd);
                    estoqueDeProdutos.add(novoProd);

                    System.out.println(" Produto " + nomeProd + " adicionado(a) ao estoque geral");
                    break;
                }

                case 6: {
                    System.out.println("[CONSULTAR HISTORICO DE VENDAS]");
                    if (historicoDeVendas.isEmpty()) {
                        System.out.println("Nenhuma venda foi realizada no sistema atualmente. Tente realizar uma venda para depois conferir o historico");
                        break;
                    }

                    System.out.println("Digite o ID de Venda (ex: V-123");
                    String idBuscado = sc.nextLine();
                    Venda vendaAchada = null;

                    for (Venda v : historicoDeVendas) {
                        if (v.getIdVenda().equals(idBuscado)) {
                            vendaAchada = v;
                            break;
                        }
                    }

                    if (vendaAchada != null) {
                        System.out.println("\n============================================================");
                        System.out.println("DETALHES DA VENDA: " + vendaAchada.getIdVenda());
                        System.out.println("Cliente: " + vendaAchada.getCliente().getNomeCliente() + " (CPF: " + vendaAchada.getCliente().getCpf() + ")");
                        System.out.println("Data: " + vendaAchada.getDataDeVenda());
                        System.out.println("------------------------------------------------------------");
                        System.out.println("PRODUTOS COMPRADOS:");
                        for (Produto prod : vendaAchada.getListaDeProdutos()) {
                            System.out.println("- " + prod.getNomeProduto() + " | R$ " + String.format("%.2f", prod.getPrecoProduto()));
                        }
                        System.out.println("------------------------------------------------------------");
                        System.out.println("EXTRATO DAS PARCELAS:");
                        DateTimeFormatter formatador = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                        for (Parcela p : vendaAchada.getListaDeParcelas()) {
                            System.out.println("Parcela Nº: " + p.getNUmeroDeParcelas() +
                                    " | Vencimento: " + p.getDataDeVencimento().format(formatador) +
                                    " | Valor: R$ " + String.format("%.2f", p.getValor()));
                        }
                        System.out.println("============================================================");
                    } else {
                        System.out.println("Venda com o ID '" + idBuscado + "' não foi encontrada.");
                    }
                    break;
                }

                case 0: {
                    System.out.println("SAINDO DO SISTEMA DO CREDIÁRIO COMPRE-BEM. Obrigado!");
                    break;
                }
                default: {
                    System.out.println("Opção Invalida! Tente Novamente.");
                    break;
                }
            }

        } while (opcao != 0);
        sc.close();
    }
}
